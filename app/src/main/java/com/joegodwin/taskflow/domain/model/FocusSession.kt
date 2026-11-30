package com.joegodwin.taskflow.domain.model

/**
 * Domain representation of a completed Pomodoro / Focus session.
 */
data class FocusSession(
    val id: String,
    val taskId: String? = null,         // optional — session may be unlinked
    val durationMinutes: Int = 25,
    val breakMinutes: Int = 5,
    val completedAt: Long = 0L,
    val notes: String? = null
)
