package com.joegodwin.taskflow

import com.joegodwin.taskflow.core.auth.TokenStorage
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.core.network.NetworkConstants
import com.joegodwin.taskflow.core.network.api.AuthApi
import com.joegodwin.taskflow.core.network.safeApiCall
import com.joegodwin.taskflow.data.model.GoalDto
import com.joegodwin.taskflow.data.model.TaskDto
import com.joegodwin.taskflow.data.model.auth.AuthResponseDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordRequestDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordResponseDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordStep1RequestDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordStep2RequestDto
import com.joegodwin.taskflow.data.model.auth.GenericMessageResponseDto
import com.joegodwin.taskflow.data.model.auth.LoginRequestDto
import com.joegodwin.taskflow.data.model.auth.MeResponseDto
import com.joegodwin.taskflow.data.model.auth.RegisterRequestDto
import com.joegodwin.taskflow.data.model.auth.ResetPasswordRequestDto
import com.joegodwin.taskflow.data.model.auth.UserDto
import com.joegodwin.taskflow.data.model.auth.VerifySecurityAnswerRequestDto
import com.joegodwin.taskflow.data.model.auth.VerifySecurityAnswerResponseDto
import com.joegodwin.taskflow.data.model.toBackendString
import com.joegodwin.taskflow.data.model.toDomain
import com.joegodwin.taskflow.data.model.toTaskPriority
import com.joegodwin.taskflow.data.repository.AuthRepositoryImpl
import com.joegodwin.taskflow.domain.model.TaskPriority
import com.joegodwin.taskflow.feature.analytics.DailyCategoryCounts
import com.joegodwin.taskflow.feature.focus.FocusMode
import com.joegodwin.taskflow.feature.focus.FocusUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.DayOfWeek
import javax.net.ssl.SSLException

class TaskFlowUnitTests {

    @Test
    fun networkBaseUrlPointsToAndroidBackend() {
        assertEquals("https://taskflow-android.onrender.com/", NetworkConstants.BASE_URL)
        assertTrue(NetworkConstants.CONNECT_TIMEOUT_SECONDS in 10L..30L)
        assertTrue(NetworkConstants.READ_TIMEOUT_SECONDS >= 45L)
        assertTrue(NetworkConstants.CALL_TIMEOUT_SECONDS >= NetworkConstants.READ_TIMEOUT_SECONDS)
    }

    @Test
    fun safeApiCallDistinguishesTimeoutsDnsSslAndHttpErrors() = runBlocking {
        val timeoutResult = safeApiCall<String> { throw SocketTimeoutException("read timed out") }
        assertTrue(timeoutResult is Resource.Error)
        assertTrue((timeoutResult as Resource.Error).message.contains("took too long", ignoreCase = true))

        val dnsResult = safeApiCall<String> { throw UnknownHostException("taskflow-android.onrender.com") }
        assertTrue(dnsResult is Resource.Error)
        assertTrue((dnsResult as Resource.Error).message.contains("DNS", ignoreCase = true))

        val sslResult = safeApiCall<String> { throw SSLException("handshake aborted") }
        assertTrue(sslResult is Resource.Error)
        assertTrue((sslResult as Resource.Error).message.contains("Secure connection", ignoreCase = true))

        val ioResult = safeApiCall<String> { throw IOException("connection reset") }
        assertEquals("Couldn't reach server. Check your internet connection.", (ioResult as Resource.Error).message)

        val unavailableResult = safeApiCall<String> {
            Response.error(503, "".toResponseBody("text/plain".toMediaType()))
        }
        assertTrue((unavailableResult as Resource.Error).message.contains("temporarily unavailable", ignoreCase = true))

        val jsonErrorResult = safeApiCall<String> {
            Response.error(
                401,
                """{"message":"Token expired"}""".toResponseBody("application/json".toMediaType())
            )
        }
        assertEquals("Token expired", (jsonErrorResult as Resource.Error).message)
    }

    @Test(expected = CancellationException::class)
    fun safeApiCallRethrowsCancellationException() = runBlocking {
        safeApiCall<String> { throw CancellationException("cancelled") }
        Unit
    }

    @Test
    fun authRepositoryCachesUserAndInvalidatesOnLogout() = runBlocking {
        var meCallCount = 0
        val fakeApi = object : AuthApi {
            override suspend fun login(request: LoginRequestDto) =
                Response.success(AuthResponseDto("jwt-1", UserDto(id = "u1", name = "Alice", email = "a@b.com")))
            override suspend fun register(request: RegisterRequestDto) =
                Response.success(AuthResponseDto("jwt-2", UserDto(id = "u2", name = "Bob", email = "b@b.com")))
            override suspend fun forgotPasswordStep1(request: ForgotPasswordStep1RequestDto) =
                Response.success(ForgotPasswordResponseDto("Pet?"))
            override suspend fun forgotPasswordStep2(request: ForgotPasswordStep2RequestDto) =
                Response.success(GenericMessageResponseDto("ok"))
            override suspend fun forgotPassword(request: ForgotPasswordRequestDto) =
                Response.success(ForgotPasswordResponseDto("Pet?"))
            override suspend fun verifySecurityAnswer(request: VerifySecurityAnswerRequestDto) =
                Response.success(VerifySecurityAnswerResponseDto("ok", "tok"))
            override suspend fun resetPassword(request: ResetPasswordRequestDto) =
                Response.success(GenericMessageResponseDto("ok"))
            override suspend fun guest() =
                Response.success(AuthResponseDto("guest-jwt", UserDto(id = "g1", name = "Guest User", email = "g@t.io", isGuest = true)))
            override suspend fun getCurrentUser(): Response<MeResponseDto> {
                meCallCount++
                return Response.success(MeResponseDto(UserDto(id = "g1", name = "Guest User", email = "g@t.io", isGuest = true)))
            }
        }
        val fakeStorage = object : TokenStorage {
            private val state = MutableStateFlow<String?>(null)
            override suspend fun saveToken(token: String) { state.value = token }
            override suspend fun getToken(): String? = state.value
            override suspend fun clearToken() { state.value = null }
            override fun observeToken(): Flow<String?> = state
        }

        val repo = AuthRepositoryImpl(fakeApi, fakeStorage)
        val guestResult = repo.guest()
        assertTrue(guestResult is Resource.Success)
        assertEquals("guest-jwt", fakeStorage.getToken())

        val cached = repo.getCurrentUser(forceRefresh = false)
        assertTrue(cached is Resource.Success)
        assertEquals(0, meCallCount)

        val refreshed = repo.getCurrentUser(forceRefresh = true)
        assertTrue(refreshed is Resource.Success)
        assertEquals(1, meCallCount)

        repo.logout()
        assertNull(fakeStorage.getToken())
        val afterLogout = repo.getCurrentUser(forceRefresh = false)
        assertTrue(afterLogout is Resource.Error)
        assertEquals(1, meCallCount)
    }

    @Test
    fun taskDtoMapsFieldsAndCategoryToDomain() {
        val dto = TaskDto(
            id = "task-1",
            text = "Ship Android backend",
            completed = true,
            priority = "HIGH",
            category = "Work",
            dueDate = "2026-11-30T10:00:00Z",
            notes = "Verify Render ping",
            completedAt = "2026-11-30T10:15:00Z",
            createdAt = "2026-11-29T08:00:00Z"
        )

        val task = dto.toDomain()

        assertEquals("task-1", task.id)
        assertEquals("Ship Android backend", task.title)
        assertEquals("Verify Render ping", task.description)
        assertTrue(task.isCompleted)
        assertEquals(TaskPriority.HIGH, task.priority)
        assertEquals("work", task.category)
        assertNotNull(task.dueDate)
        assertNotNull(task.completedAt)
        assertTrue(task.createdAt > 0L)
    }

    @Test
    fun taskDtoBlankNotesAndUnknownPriorityFallbackSafely() {
        val dto = TaskDto(
            id = "task-2",
            text = "General task",
            priority = "unknown",
            category = "",
            notes = "   "
        )

        val task = dto.toDomain()

        assertNull(task.description)
        assertEquals(TaskPriority.MEDIUM, task.priority)
        assertEquals("other", task.category)
        assertEquals(TaskPriority.LOW, "low".toTaskPriority())
        assertEquals("high", TaskPriority.HIGH.toBackendString())
    }

    @Test
    fun goalDtoMapsProgressAndCompletionCorrectly() {
        val inProgressDto = GoalDto(
            id = "goal-1",
            title = "Complete 50 tasks",
            target = 50,
            current = 25,
            unit = "tasks"
        )
        val inProgress = inProgressDto.toDomain()
        assertEquals(0.5f, inProgress.progress, 0.001f)
        assertFalse(inProgress.isCompleted)

        val doneDto = GoalDto(
            id = "goal-2",
            title = "Zero target edge",
            target = 0,
            current = 0
        )
        val zeroTarget = doneDto.toDomain()
        assertEquals(0f, zeroTarget.progress, 0.001f)
        assertTrue(zeroTarget.isCompleted)
    }

    @Test
    fun focusUiStateFormatsTimeAndProgressAccurately() {
        val initial = FocusUiState()
        assertEquals("25:00", initial.formattedTime)
        assertEquals(1f, initial.progress, 0.001f)

        val halfway = FocusUiState(
            mode = FocusMode.SHORT_BREAK,
            selectedDurationMinutes = 10,
            remainingMillis = 5 * 60_000L
        )
        assertEquals("05:00", halfway.formattedTime)
        assertEquals(0.5f, halfway.progress, 0.001f)

        val subSecond = FocusUiState(
            selectedDurationMinutes = 1,
            remainingMillis = 500L
        )
        assertEquals("00:01", subSecond.formattedTime)
    }

    @Test
    fun dailyCategoryCountsSumsAllCategories() {
        val counts = DailyCategoryCounts(
            dayOfWeek = DayOfWeek.MONDAY,
            label = "Mon",
            work = 2,
            personal = 1,
            learning = 3,
            other = 1
        )
        assertEquals(7, counts.total)
    }
}
