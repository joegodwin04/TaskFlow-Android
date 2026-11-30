package com.joegodwin.taskflow.domain.model

/**
 * Domain representation of a single task.
 */
data class Task(
    val id: String,
    val title: String,
    val description: String? = null,
    val isCompleted: Boolean = false,
    val dueDate: Long? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: String = "other",
    val completedAt: Long? = null,
    val goalId: String? = null,
    val createdAt: Long = 0L
)

enum class TaskPriority { LOW, MEDIUM, HIGH }
