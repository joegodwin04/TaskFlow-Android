package com.joegodwin.taskflow.data.repository

import com.joegodwin.taskflow.core.auth.TokenStorage
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.core.network.api.AuthApi
import com.joegodwin.taskflow.core.network.safeApiCall
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordRequestDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordStep1RequestDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordStep2RequestDto
import com.joegodwin.taskflow.data.model.auth.LoginRequestDto
import com.joegodwin.taskflow.data.model.auth.RegisterRequestDto
import com.joegodwin.taskflow.data.model.auth.ResetPasswordRequestDto
import com.joegodwin.taskflow.data.model.auth.VerifySecurityAnswerRequestDto
import com.joegodwin.taskflow.domain.model.User
import com.joegodwin.taskflow.domain.repository.AuthRepository

/**
 * Concrete implementation of [AuthRepository].
 *
 * Backend login/signup response shape:
 *   { "token": "...", "user": { "id": "<UUID>", "name": "...", "email": "...", ... } }
 *
 * Backend GET /api/auth/me response shape:
 *   { "user": { "id": "<UUID>", "name": "...", "email": "...", ... } }
 *
 * All field access goes through the nested .user object accordingly.
 */
class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage
) : AuthRepository {

    @Volatile
    private var cachedUser: User? = null

    override suspend fun login(email: String, password: String, remember: Boolean): Resource<User> {
        val request = LoginRequestDto(email, password, remember)
        val result = safeApiCall { authApi.login(request) }

        return when (result) {
            is Resource.Success -> {
                tokenStorage.saveToken(result.data.token)
                val user = User(
                    id = result.data.user.id,
                    name = result.data.user.name,
                    email = result.data.user.email,
                    isGuest = result.data.user.isGuest
                )
                cachedUser = user
                Resource.Success(user)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        securityQuestion: String,
        securityAnswer: String,
        username: String?
    ): Resource<User> {
        val request = RegisterRequestDto(
            name = name,
            email = email,
            password = password,
            securityQuestion = securityQuestion,
            securityAnswer = securityAnswer,
            username = username
        )
        val result = safeApiCall { authApi.register(request) }

        return when (result) {
            is Resource.Success -> {
                tokenStorage.saveToken(result.data.token)
                val user = User(
                    id = result.data.user.id,
                    name = result.data.user.name,
                    email = result.data.user.email,
                    isGuest = result.data.user.isGuest
                )
                cachedUser = user
                Resource.Success(user)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun getSecurityQuestion(email: String): Resource<String> {
        val request = ForgotPasswordStep1RequestDto(email.trim())
        val result = safeApiCall { authApi.forgotPasswordStep1(request) }

        return when (result) {
            is Resource.Success -> Resource.Success(result.data.securityQuestion)
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun resetPassword(
        email: String,
        securityAnswer: String,
        newPassword: String
    ): Resource<Unit> {
        val request = ForgotPasswordStep2RequestDto(
            email = email.trim(),
            securityAnswer = securityAnswer.trim(),
            newPassword = newPassword
        )
        val result = safeApiCall { authApi.forgotPasswordStep2(request) }

        return when (result) {
            is Resource.Success -> Resource.Success(Unit)
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun forgotPassword(email: String): Resource<String> {
        return getSecurityQuestion(email)
    }

    override suspend fun verifySecurityAnswer(email: String, securityAnswer: String): Resource<String> {
        val request = VerifySecurityAnswerRequestDto(email, securityAnswer)
        val result = safeApiCall { authApi.verifySecurityAnswer(request) }

        return when (result) {
            is Resource.Success -> Resource.Success(result.data.resetToken)
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun resetPassword(token: String, newPassword: String): Resource<Unit> {
        val request = ResetPasswordRequestDto(token, newPassword)
        val result = safeApiCall { authApi.resetPassword(request) }

        return when (result) {
            is Resource.Success -> Resource.Success(Unit)
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun guest(): Resource<User> {
        val result = safeApiCall { authApi.guest() }

        return when (result) {
            is Resource.Success -> {
                tokenStorage.saveToken(result.data.token)
                val user = User(
                    id = result.data.user.id,
                    name = result.data.user.name,
                    email = result.data.user.email,
                    isGuest = result.data.user.isGuest
                )
                cachedUser = user
                Resource.Success(user)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun logout(): Resource<Unit> {
        cachedUser = null
        tokenStorage.clearToken()
        return Resource.Success(Unit)
    }

    override suspend fun getCurrentUser(forceRefresh: Boolean): Resource<User> {
        val token = tokenStorage.getToken()
        if (token.isNullOrBlank()) {
            cachedUser = null
            return Resource.Error("Session expired. Please log in again.")
        }

        val existing = cachedUser
        if (!forceRefresh && existing != null) {
            return Resource.Success(existing)
        }

        val result = safeApiCall { authApi.getCurrentUser() }

        return when (result) {
            is Resource.Success -> {
                val user = User(
                    id = result.data.user.id,
                    name = result.data.user.name,
                    email = result.data.user.email,
                    isGuest = result.data.user.isGuest
                )
                cachedUser = user
                Resource.Success(user)
            }
            is Resource.Error -> {
                if (tokenStorage.getToken().isNullOrBlank()) {
                    cachedUser = null
                }
                Resource.Error(result.message)
            }
            is Resource.Loading -> Resource.Loading
        }
    }
}
