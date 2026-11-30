package com.joegodwin.taskflow.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.TaskPriority
import com.joegodwin.taskflow.domain.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI State for the quick-add task bottom sheet.
 */
data class QuickAddUiState(
    val title: String = "",
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Manages task creation through the real backend repository.
 */
class QuickAddViewModel(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuickAddUiState())
    val uiState: StateFlow<QuickAddUiState> = _uiState.asStateFlow()

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, errorMessage = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun onPriorityChange(priority: TaskPriority) {
        _uiState.update { it.copy(priority = priority) }
    }

    /**
     * Submits the new task to the backend via [TaskRepository].
     * Validates input, prevents duplicate submissions while loading,
     * preserves user input on failure, and signals [isSaved] only on backend confirmation.
     */
    fun onSave() {
        val current = _uiState.value
        if (current.isLoading) return

        val trimmedTitle = current.title.trim()
        if (trimmedTitle.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Task title cannot be empty.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = taskRepository.createTask(
                title = trimmedTitle,
                description = current.description.trim().ifBlank { null },
                dueDate = null,
                priority = current.priority,
                goalId = null
            )

            when (result) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSaved = true,
                            title = "",
                            description = "",
                            priority = TaskPriority.MEDIUM,
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    // Preserve title, description, and priority so the user doesn't lose entered data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message ?: "Failed to save task. Please try again."
                        )
                    }
                }
                is Resource.Loading -> {
                    // Already managed by isLoading = true
                }
            }
        }
    }

    /**
     * Acknowledges that the caller handled the [isSaved] event.
     */
    fun onSaveConsumed() {
        _uiState.update { it.copy(isSaved = false) }
    }

    /**
     * Resets form state when sheet is dismissed without saving.
     */
    fun onDismiss() {
        if (!_uiState.value.isLoading) {
            _uiState.update {
                it.copy(
                    title = "",
                    description = "",
                    priority = TaskPriority.MEDIUM,
                    errorMessage = null
                )
            }
        }
    }
}

class QuickAddViewModelFactory(
    private val taskRepository: TaskRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return QuickAddViewModel(taskRepository) as T
    }
}
