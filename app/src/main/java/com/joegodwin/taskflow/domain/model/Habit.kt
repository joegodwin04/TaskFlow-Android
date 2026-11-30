package com.joegodwin.taskflow.domain.model

/**
 * Domain representation of a recurring Habit.
 */
data class Habit(
    val id: String,
    val title: String,
    val description: String? = null,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val streak: Int = 0,
    val isCompletedToday: Boolean = false,
    val createdAt: Long = 0L
)

enum class HabitFrequency { DAILY, WEEKLY, CUSTOM }
