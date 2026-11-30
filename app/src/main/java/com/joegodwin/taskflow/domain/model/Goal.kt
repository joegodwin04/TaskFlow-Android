package com.joegodwin.taskflow.domain.model

/**
 * Domain representation of a user-defined Goal.
 */
data class Goal(
    val id: String,
    val title: String,
    val icon: String = "🎯",
    val color: String = "#7c6af7",
    val target: Int = 10,
    val current: Int = 0,
    val unit: String = "",
    val dueDate: String? = null,
    val createdAt: Long = 0L
) {
    val progress: Float
        get() = if (target > 0) (current.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f

    val isCompleted: Boolean
        get() = current >= target
}
