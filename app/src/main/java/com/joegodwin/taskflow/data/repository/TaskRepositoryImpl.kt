package com.joegodwin.taskflow.data.repository

import com.joegodwin.taskflow.core.auth.TokenStorage
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.core.network.api.TaskApi
import com.joegodwin.taskflow.core.network.safeApiCall
import com.joegodwin.taskflow.data.model.CreateTaskRequestDto
import com.joegodwin.taskflow.data.model.UpdateTaskRequestDto
import com.joegodwin.taskflow.data.model.formatMillisToIsoDate
import com.joegodwin.taskflow.data.model.toBackendString
import com.joegodwin.taskflow.data.model.toDomain
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.domain.model.TaskPriority
import com.joegodwin.taskflow.domain.repository.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Concrete implementation of [TaskRepository] backed by the TaskFlow Express API.
 * Maintains a live shared [MutableStateFlow] cache so that mutations (such as Quick Add)
 * immediately propagate to all observing screens (Home, Tasks) without manual page reloads.
 */
class TaskRepositoryImpl(
    private val taskApi: TaskApi,
    private val tokenStorage: TokenStorage
) : TaskRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _tasksFlow = MutableStateFlow<Resource<List<Task>>>(Resource.Loading)

    @Volatile
    private var hasFetchedInitial: Boolean = false

    override fun getTasks(): Flow<Resource<List<Task>>> {
        if (!hasFetchedInitial) {
            hasFetchedInitial = true
            repositoryScope.launch {
                refreshTasks()
            }
        }
        return _tasksFlow.asStateFlow()
    }

    override suspend fun refreshTasks(): Resource<List<Task>> = withContext(Dispatchers.IO) {
        val token = tokenStorage.getToken()
        if (token.isNullOrBlank()) {
            val error = Resource.Error("User is not authenticated. Please log in.")
            _tasksFlow.value = error
            return@withContext error
        }

        // Only show loading if we don't have cached data yet
        if (_tasksFlow.value !is Resource.Success) {
            _tasksFlow.value = Resource.Loading
        }

        val result = safeApiCall { taskApi.getTasks() }
        when (result) {
            is Resource.Success -> {
                val domainTasks = result.data
                    .filter { it.deletedAt == null }
                    .map { it.toDomain() }
                val success = Resource.Success(domainTasks)
                _tasksFlow.value = success
                success
            }
            is Resource.Error -> {
                val error = Resource.Error(result.message)
                // Always surface auth/expiration errors to state flow
                _tasksFlow.value = error
                error
            }
            is Resource.Loading -> {
                Resource.Loading
            }
        }
    }

    override fun getTasksByGoal(goalId: String): Flow<Resource<List<Task>>> {
        return getTasks().map { resource ->
            when (resource) {
                is Resource.Success -> Resource.Success(resource.data.filter { it.goalId == goalId })
                is Resource.Error -> Resource.Error(resource.message)
                is Resource.Loading -> Resource.Loading
            }
        }
    }

    override suspend fun getTaskById(id: String): Resource<Task> = withContext(Dispatchers.IO) {
        val currentTasks = (_tasksFlow.value as? Resource.Success)?.data
        val found = currentTasks?.find { it.id == id }
        if (found != null) {
            return@withContext Resource.Success(found)
        }

        // Refresh and check again
        when (val refreshed = refreshTasks()) {
            is Resource.Success -> {
                val refreshedTask = refreshed.data.find { it.id == id }
                if (refreshedTask != null) {
                    Resource.Success(refreshedTask)
                } else {
                    Resource.Error("Task not found.")
                }
            }
            is Resource.Error -> Resource.Error(refreshed.message)
            is Resource.Loading -> Resource.Error("Unable to retrieve task.")
        }
    }

    override suspend fun createTask(
        title: String,
        description: String?,
        dueDate: Long?,
        priority: TaskPriority,
        goalId: String?
    ): Resource<Task> = withContext(Dispatchers.IO) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            return@withContext Resource.Error("Task title is required.")
        }

        val token = tokenStorage.getToken()
        if (token.isNullOrBlank()) {
            return@withContext Resource.Error("User is not authenticated. Please log in.")
        }

        val request = CreateTaskRequestDto(
            text = trimmedTitle,
            priority = priority.toBackendString(),
            dueDate = formatMillisToIsoDate(dueDate),
            notes = description?.trim() ?: ""
        )

        val result = safeApiCall { taskApi.createTask(request) }
        when (result) {
            is Resource.Success -> {
                val createdTask = result.data.toDomain()
                // Immediately prepend to shared state for instantaneous UI feedback
                val currentList = (_tasksFlow.value as? Resource.Success)?.data ?: emptyList()
                val updatedList = listOf(createdTask) + currentList.filter { it.id != createdTask.id }
                _tasksFlow.value = Resource.Success(updatedList)

                // Trigger background refresh to sync with server routines / backend timestamps
                repositoryScope.launch {
                    refreshTasks()
                }

                Resource.Success(createdTask)
            }
            is Resource.Error -> {
                Resource.Error(result.message)
            }
            is Resource.Loading -> {
                Resource.Loading
            }
        }
    }

    override suspend fun updateTask(task: Task): Resource<Task> = withContext(Dispatchers.IO) {
        val request = UpdateTaskRequestDto(
            text = task.title,
            notes = task.description ?: "",
            completed = task.isCompleted,
            priority = task.priority.toBackendString(),
            dueDate = formatMillisToIsoDate(task.dueDate)
        )

        val result = safeApiCall { taskApi.updateTask(task.id, request) }
        when (result) {
            is Resource.Success -> {
                val updated = result.data.toDomain()
                val currentList = (_tasksFlow.value as? Resource.Success)?.data ?: emptyList()
                val updatedList = currentList.map { if (it.id == updated.id) updated else it }
                _tasksFlow.value = Resource.Success(updatedList)
                Resource.Success(updated)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun deleteTask(id: String): Resource<Unit> = withContext(Dispatchers.IO) {
        val result = safeApiCall { taskApi.deleteTask(id) }
        when (result) {
            is Resource.Success -> {
                val currentList = (_tasksFlow.value as? Resource.Success)?.data ?: emptyList()
                _tasksFlow.value = Resource.Success(currentList.filter { it.id != id })
                Resource.Success(Unit)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun toggleTaskCompletion(id: String): Resource<Task> = withContext(Dispatchers.IO) {
        val currentList = (_tasksFlow.value as? Resource.Success)?.data ?: emptyList()
        val currentTask = currentList.find { it.id == id }
        val newCompleted = if (currentTask != null) !currentTask.isCompleted else true

        val request = UpdateTaskRequestDto(completed = newCompleted)
        val result = safeApiCall { taskApi.updateTask(id, request) }
        when (result) {
            is Resource.Success -> {
                val updated = result.data.toDomain()
                val updatedList = currentList.map { if (it.id == updated.id) updated else it }
                _tasksFlow.value = Resource.Success(updatedList)
                Resource.Success(updated)
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }

    override fun clearCache() {
        hasFetchedInitial = false
        _tasksFlow.value = Resource.Loading
    }
}
