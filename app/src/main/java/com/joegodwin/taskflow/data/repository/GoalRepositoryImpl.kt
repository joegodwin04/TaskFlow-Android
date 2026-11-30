package com.joegodwin.taskflow.data.repository

import com.joegodwin.taskflow.core.auth.TokenStorage
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.core.network.api.GoalApi
import com.joegodwin.taskflow.core.network.safeApiCall
import com.joegodwin.taskflow.data.model.CreateGoalRequestDto
import com.joegodwin.taskflow.data.model.UpdateGoalRequestDto
import com.joegodwin.taskflow.data.model.toDomain
import com.joegodwin.taskflow.domain.model.Goal
import com.joegodwin.taskflow.domain.repository.GoalRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Concrete implementation of [GoalRepository] backed by the TaskFlow Express API.
 * Maintains a live shared [MutableStateFlow] cache for immediate UI updates.
 */
class GoalRepositoryImpl(
    private val goalApi: GoalApi,
    private val tokenStorage: TokenStorage
) : GoalRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _goalsFlow = MutableStateFlow<Resource<List<Goal>>>(Resource.Loading)

    @Volatile
    private var hasFetchedInitial: Boolean = false

    override fun getGoals(): Flow<Resource<List<Goal>>> {
        if (!hasFetchedInitial) {
            hasFetchedInitial = true
            repositoryScope.launch {
                refreshGoals()
            }
        }
        return _goalsFlow.asStateFlow()
    }

    override suspend fun refreshGoals(): Resource<List<Goal>> = withContext(Dispatchers.IO) {
        val token = tokenStorage.getToken()
        if (token.isNullOrBlank()) {
            val error = Resource.Error("User is not authenticated. Please log in.")
            _goalsFlow.value = error
            return@withContext error
        }

        if (_goalsFlow.value !is Resource.Success) {
            _goalsFlow.value = Resource.Loading
        }

        val result = safeApiCall { goalApi.getGoals() }
        when (result) {
            is Resource.Success -> {
                val domainGoals = result.data.map { it.toDomain() }
                val success = Resource.Success(domainGoals)
                _goalsFlow.value = success
                success
            }
            is Resource.Error -> {
                val error = Resource.Error(result.message)
                _goalsFlow.value = error
                error
            }
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun createGoal(
        title: String,
        icon: String,
        color: String,
        target: Int,
        unit: String,
        dueDate: String
    ): Resource<Goal> = withContext(Dispatchers.IO) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            return@withContext Resource.Error("Goal title is required.")
        }

        val request = CreateGoalRequestDto(
            title = trimmedTitle,
            icon = icon.ifBlank { "🎯" },
            color = color.ifBlank { "#7c6af7" },
            target = target.coerceAtLeast(1),
            unit = unit.trim(),
            dueDate = dueDate.trim()
        )

        val result = safeApiCall { goalApi.createGoal(request) }
        when (result) {
            is Resource.Success -> {
                val created = result.data.toDomain()
                val currentList = (_goalsFlow.value as? Resource.Success)?.data ?: emptyList()
                _goalsFlow.value = Resource.Success(currentList + created)
                Resource.Success(created)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun incrementGoal(id: String): Resource<Goal> = withContext(Dispatchers.IO) {
        val request = UpdateGoalRequestDto(increment = 1)
        val result = safeApiCall { goalApi.updateGoal(id, request) }
        when (result) {
            is Resource.Success -> {
                val updated = result.data.toDomain()
                val currentList = (_goalsFlow.value as? Resource.Success)?.data ?: emptyList()
                _goalsFlow.value = Resource.Success(currentList.map { if (it.id == updated.id) updated else it })
                Resource.Success(updated)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun decrementGoal(id: String): Resource<Goal> = withContext(Dispatchers.IO) {
        val request = UpdateGoalRequestDto(decrement = 1)
        val result = safeApiCall { goalApi.updateGoal(id, request) }
        when (result) {
            is Resource.Success -> {
                val updated = result.data.toDomain()
                val currentList = (_goalsFlow.value as? Resource.Success)?.data ?: emptyList()
                _goalsFlow.value = Resource.Success(currentList.map { if (it.id == updated.id) updated else it })
                Resource.Success(updated)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun updateGoal(
        id: String,
        title: String?,
        icon: String?,
        color: String?,
        target: Int?,
        current: Int?,
        unit: String?,
        dueDate: String?
    ): Resource<Goal> = withContext(Dispatchers.IO) {
        val request = UpdateGoalRequestDto(
            title = title?.trim(),
            icon = icon,
            color = color,
            target = target,
            current = current,
            unit = unit?.trim(),
            dueDate = dueDate?.trim()
        )

        val result = safeApiCall { goalApi.updateGoal(id, request) }
        when (result) {
            is Resource.Success -> {
                val updated = result.data.toDomain()
                val currentList = (_goalsFlow.value as? Resource.Success)?.data ?: emptyList()
                _goalsFlow.value = Resource.Success(currentList.map { if (it.id == updated.id) updated else it })
                Resource.Success(updated)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun deleteGoal(id: String): Resource<Unit> = withContext(Dispatchers.IO) {
        val result = safeApiCall { goalApi.deleteGoal(id) }
        when (result) {
            is Resource.Success -> {
                val currentList = (_goalsFlow.value as? Resource.Success)?.data ?: emptyList()
                _goalsFlow.value = Resource.Success(currentList.filter { it.id != id })
                Resource.Success(Unit)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override fun clearCache() {
        hasFetchedInitial = false
        _goalsFlow.value = Resource.Loading
    }
}
