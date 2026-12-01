package com.joegodwin.taskflow.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.domain.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.joegodwin.taskflow.domain.model.Goal
import com.joegodwin.taskflow.domain.repository.AuthRepository
import com.joegodwin.taskflow.domain.repository.GoalRepository

/**
 * UI State for the Home screen dashboard.
 */
data class HomeUiState(
    val tasks: List<Task> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val userName: String = "TaskFlow User",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * ViewModel for Home screen, backed by the shared [TaskRepository], optional [GoalRepository],
 * and optional [AuthRepository].
 */
class HomeViewModel(
    private val taskRepository: TaskRepository,
    private val goalRepository: GoalRepository? = null,
    private val authRepository: AuthRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeTasks()
        observeGoals()
        loadCurrentUser()
    }

    private fun loadCurrentUser(forceRefresh: Boolean = false) {
        val repo = authRepository ?: return
        viewModelScope.launch {
            when (val result = repo.getCurrentUser(forceRefresh = forceRefresh)) {
                is Resource.Success -> {
                    val name = result.data.name.trim()
                    if (name.isNotEmpty()) {
                        _uiState.update { it.copy(userName = name) }
                    }
                }
                is Resource.Error, is Resource.Loading -> {
                    // Preserve fallback userName without disrupting the dashboard
                }
            }
        }
    }

    private fun observeGoals() {
        val repo = goalRepository ?: return
        viewModelScope.launch {
            repo.getGoals().collect { resource ->
                if (resource is Resource.Success) {
                    _uiState.update { it.copy(goals = resource.data) }
                }
            }
        }
    }

    private fun observeTasks() {
        viewModelScope.launch {
            taskRepository.getTasks().collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                tasks = resource.data,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = resource.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun refresh() {
        loadCurrentUser(forceRefresh = true)
        viewModelScope.launch {
            taskRepository.refreshTasks()
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            taskRepository.toggleTaskCompletion(task.id)
        }
    }
}

class HomeViewModelFactory(
    private val taskRepository: TaskRepository,
    private val goalRepository: GoalRepository? = null,
    private val authRepository: AuthRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HomeViewModel(taskRepository, goalRepository, authRepository) as T
    }
}
