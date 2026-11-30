package com.joegodwin.taskflow.domain.model

/**
 * Domain representation of a daily/weekly Routine — an ordered sequence of steps
 * the user commits to completing in a single session.
 */
data class Routine(
    val id: String,
    val title: String,
    val description: String? = null,
    val steps: List<RoutineStep> = emptyList(),
    val scheduledTime: Long? = null,  // epoch millis for reminder
    val isActive: Boolean = true,
    val createdAt: Long = 0L
)

data class RoutineStep(
    val id: String,
    val title: String,
    val durationMinutes: Int = 5,
    val isCompleted: Boolean = false
)
