package com.joegodwin.taskflow.feature.routines

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.joegodwin.taskflow.domain.model.Routine

data class RoutinesUiState(
    val routines: List<Routine> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class RoutinesViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RoutinesUiState())
    val uiState: StateFlow<RoutinesUiState> = _uiState.asStateFlow()
}
