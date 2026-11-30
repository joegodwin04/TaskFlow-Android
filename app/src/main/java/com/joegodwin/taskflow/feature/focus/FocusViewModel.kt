package com.joegodwin.taskflow.feature.focus

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FocusMode(
    val label: String,
    val defaultMinutes: Int,
    val presetMinutes: List<Int>
) {
    FOCUS("Focus", 25, listOf(15, 25, 45, 60)),
    SHORT_BREAK("Short Break", 5, listOf(3, 5, 10)),
    LONG_BREAK("Long Break", 15, listOf(10, 15, 20, 30))
}

data class FocusUiState(
    val mode: FocusMode = FocusMode.FOCUS,
    val selectedDurationMinutes: Int = FocusMode.FOCUS.defaultMinutes,
    val remainingMillis: Long = FocusMode.FOCUS.defaultMinutes * 60_000L,
    val isTimerRunning: Boolean = false,
    val hasStarted: Boolean = false,
    val completedSessions: Int = 0,
    val totalFocusMinutes: Int = 0,
    val completionMessage: String? = null
) {
    val totalDurationMillis: Long
        get() = selectedDurationMinutes * 60_000L

    val remainingSeconds: Int
        get() = ((remainingMillis + 999L) / 1000L).toInt().coerceAtLeast(0)

    val progress: Float
        get() = if (totalDurationMillis > 0L) {
            (remainingMillis.toFloat() / totalDurationMillis.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    val formattedTime: String
        get() {
            val totalSecs = remainingSeconds
            val mins = totalSecs / 60
            val secs = totalSecs % 60
            return "%02d:%02d".format(mins, secs)
        }
}

/**
 * Elapsed-time-based Pomodoro / Focus Timer ViewModel.
 *
 * Uses [SystemClock.elapsedRealtime] so backgrounding or recomposition does not
 * cause timer drift. Scoped to [MainScreen] so state persists across tab switches.
 */
class FocusViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private val modeDurations = mutableMapOf(
        FocusMode.FOCUS to FocusMode.FOCUS.defaultMinutes,
        FocusMode.SHORT_BREAK to FocusMode.SHORT_BREAK.defaultMinutes,
        FocusMode.LONG_BREAK to FocusMode.LONG_BREAK.defaultMinutes
    )

    private var endTimeElapsedMs: Long? = null
    private var tickerJob: Job? = null

    fun selectMode(mode: FocusMode) {
        if (_uiState.value.mode == mode && !_uiState.value.isTimerRunning && !_uiState.value.hasStarted) {
            return
        }
        stopTicker()
        endTimeElapsedMs = null
        val duration = modeDurations[mode] ?: mode.defaultMinutes
        _uiState.update {
            it.copy(
                mode = mode,
                selectedDurationMinutes = duration,
                remainingMillis = duration * 60_000L,
                isTimerRunning = false,
                hasStarted = false,
                completionMessage = null
            )
        }
    }

    fun selectDuration(minutes: Int) {
        val current = _uiState.value
        if (current.isTimerRunning) return
        val clamped = minutes.coerceIn(1, 120)
        modeDurations[current.mode] = clamped
        endTimeElapsedMs = null
        _uiState.update {
            it.copy(
                selectedDurationMinutes = clamped,
                remainingMillis = clamped * 60_000L,
                hasStarted = false,
                completionMessage = null
            )
        }
    }

    fun toggleStartPause() {
        if (_uiState.value.isTimerRunning) {
            pauseTimer()
        } else {
            startOrResumeTimer()
        }
    }

    fun startOrResumeTimer() {
        val current = _uiState.value
        if (current.isTimerRunning) return

        val startFromMillis = if (current.remainingMillis <= 0L) {
            current.totalDurationMillis
        } else {
            current.remainingMillis
        }

        endTimeElapsedMs = SystemClock.elapsedRealtime() + startFromMillis
        _uiState.update {
            it.copy(
                remainingMillis = startFromMillis,
                isTimerRunning = true,
                hasStarted = true,
                completionMessage = null
            )
        }
        startTicker()
    }

    fun pauseTimer() {
        val remaining = computeRemainingMillis()
        stopTicker()
        endTimeElapsedMs = null
        _uiState.update {
            it.copy(
                remainingMillis = remaining,
                isTimerRunning = false
            )
        }
    }

    fun resetTimer() {
        stopTicker()
        endTimeElapsedMs = null
        val duration = _uiState.value.selectedDurationMinutes
        _uiState.update {
            it.copy(
                remainingMillis = duration * 60_000L,
                isTimerRunning = false,
                hasStarted = false,
                completionMessage = null
            )
        }
    }

    fun dismissCompletionMessage() {
        _uiState.update { it.copy(completionMessage = null) }
    }

    /**
     * Re-syncs the countdown against [SystemClock.elapsedRealtime] when returning
     * from background or another screen.
     */
    fun syncWithClock() {
        if (!_uiState.value.isTimerRunning) return
        val remaining = computeRemainingMillis()
        if (remaining <= 0L) {
            onSessionCompleted()
        } else {
            _uiState.update { it.copy(remainingMillis = remaining) }
            if (tickerJob?.isActive != true) {
                startTicker()
            }
        }
    }

    private fun startTicker() {
        stopTicker()
        tickerJob = viewModelScope.launch {
            while (true) {
                val remaining = computeRemainingMillis()
                if (remaining <= 0L) {
                    onSessionCompleted()
                    break
                }
                _uiState.update { it.copy(remainingMillis = remaining) }
                delay(200L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun computeRemainingMillis(): Long {
        val end = endTimeElapsedMs ?: return _uiState.value.remainingMillis
        return (end - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
    }

    private fun onSessionCompleted() {
        stopTicker()
        endTimeElapsedMs = null
        val current = _uiState.value
        val nextCompleted = if (current.mode == FocusMode.FOCUS) {
            current.completedSessions + 1
        } else {
            current.completedSessions
        }
        val nextMinutes = if (current.mode == FocusMode.FOCUS) {
            current.totalFocusMinutes + current.selectedDurationMinutes
        } else {
            current.totalFocusMinutes
        }
        val message = when (current.mode) {
            FocusMode.FOCUS -> "Focus session complete! Great work — take a short break."
            FocusMode.SHORT_BREAK -> "Short break finished! Ready to focus again."
            FocusMode.LONG_BREAK -> "Long break finished! Ready for your next focus block."
        }

        _uiState.update {
            it.copy(
                remainingMillis = 0L,
                isTimerRunning = false,
                hasStarted = false,
                completedSessions = nextCompleted,
                totalFocusMinutes = nextMinutes,
                completionMessage = message
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTicker()
    }
}
