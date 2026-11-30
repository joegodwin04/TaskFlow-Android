package com.joegodwin.taskflow.feature.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.Goal
import com.joegodwin.taskflow.domain.repository.GoalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GoalsUiState(
    val goals: List<Goal> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isCreating: Boolean = false,
    val userFeedback: String? = null
)

class GoalsViewModel(
    private val goalRepository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalsUiState())
    val uiState: StateFlow<GoalsUiState> = _uiState.asStateFlow()

    init {
        observeGoals()
    }

    private fun observeGoals() {
        viewModelScope.launch {
            goalRepository.getGoals().collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                goals = resource.data,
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
        viewModelScope.launch {
            goalRepository.refreshGoals()
        }
    }

    fun incrementGoal(goal: Goal) {
        viewModelScope.launch {
            when (val result = goalRepository.incrementGoal(goal.id)) {
                is Resource.Error -> {
                    _uiState.update { it.copy(userFeedback = result.message) }
                }
                else -> {}
            }
        }
    }

    fun decrementGoal(goal: Goal) {
        viewModelScope.launch {
            when (val result = goalRepository.decrementGoal(goal.id)) {
                is Resource.Error -> {
                    _uiState.update { it.copy(userFeedback = result.message) }
                }
                else -> {}
            }
        }
    }

    fun createGoal(
        title: String,
        icon: String,
        color: String,
        target: Int,
        unit: String,
        dueDate: String,
        onSuccess: () -> Unit
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(userFeedback = "Goal title cannot be empty.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true) }
            val result = goalRepository.createGoal(
                title = title.trim(),
                icon = icon.ifBlank { "🎯" },
                color = color.ifBlank { "#7c6af7" },
                target = target,
                unit = unit.trim(),
                dueDate = dueDate.trim()
            )
            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isCreating = false, userFeedback = "Goal created!") }
                    onSuccess()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isCreating = false, userFeedback = result.message) }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isCreating = true) }
                }
            }
        }
    }

    fun updateGoal(
        id: String,
        title: String,
        icon: String,
        color: String,
        target: Int,
        current: Int,
        unit: String,
        dueDate: String,
        onSuccess: () -> Unit
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(userFeedback = "Goal title cannot be empty.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true) }
            val result = goalRepository.updateGoal(
                id = id,
                title = title.trim(),
                icon = icon,
                color = color,
                target = target,
                current = current,
                unit = unit.trim(),
                dueDate = dueDate.trim()
            )
            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isCreating = false, userFeedback = "Goal updated!") }
                    onSuccess()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isCreating = false, userFeedback = result.message) }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isCreating = true) }
                }
            }
        }
    }

    fun deleteGoal(id: String) {
        viewModelScope.launch {
            when (val result = goalRepository.deleteGoal(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(userFeedback = "Goal deleted") }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(userFeedback = result.message) }
                }
                else -> {}
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(userFeedback = null) }
    }
}

class GoalsViewModelFactory(
    private val goalRepository: GoalRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GoalsViewModel(goalRepository) as T
    }
}
