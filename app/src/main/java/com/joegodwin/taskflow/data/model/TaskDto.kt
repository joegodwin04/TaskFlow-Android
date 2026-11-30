package com.joegodwin.taskflow.data.model

import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.domain.model.TaskPriority
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.OffsetDateTime

/**
 * Data Transfer Object for Task as returned by the TaskFlow Express API.
 * Matches the Sequelize model defined in Todo-app/server/models/Task.js.
 */
@Serializable
data class TaskDto(
    @SerialName("id") val id: String,
    @SerialName("userId") val userId: String = "",
    @SerialName("text") val text: String,
    @SerialName("completed") val completed: Boolean = false,
    @SerialName("priority") val priority: String = "medium",
    @SerialName("category") val category: String = "other",
    @SerialName("dueDate") val dueDate: String? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("completedAt") val completedAt: String? = null,
    @SerialName("deletedAt") val deletedAt: String? = null,
    @SerialName("archivedAt") val archivedAt: String? = null,
    @SerialName("routineId") val routineId: String? = null,
    @SerialName("routineDate") val routineDate: String? = null,
    @SerialName("isMissed") val isMissed: Boolean = false,
    @SerialName("createdAt") val createdAt: String? = null,
    @SerialName("updatedAt") val updatedAt: String? = null
)

/**
 * Request payload for POST /api/tasks
 */
@Serializable
data class CreateTaskRequestDto(
    @SerialName("text") val text: String,
    @SerialName("priority") val priority: String = "medium",
    @SerialName("category") val category: String = "other",
    @SerialName("dueDate") val dueDate: String? = null,
    @SerialName("notes") val notes: String = ""
)

/**
 * Request payload for PUT /api/tasks/:id
 */
@Serializable
data class UpdateTaskRequestDto(
    @SerialName("completed") val completed: Boolean? = null,
    @SerialName("text") val text: String? = null,
    @SerialName("priority") val priority: String? = null,
    @SerialName("category") val category: String? = null,
    @SerialName("dueDate") val dueDate: String? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("deletedAt") val deletedAt: String? = null,
    @SerialName("archivedAt") val archivedAt: String? = null
)

// ─────────────────────────────────────────────────────────────────────────────
// Mapping extensions
// ─────────────────────────────────────────────────────────────────────────────

fun TaskDto.toDomain(): Task {
    return Task(
        id = id,
        title = text,
        description = notes?.takeIf { it.isNotBlank() },
        isCompleted = completed,
        dueDate = parseIsoDateToMillis(dueDate),
        priority = priority.toTaskPriority(),
        category = category.ifBlank { "other" }.lowercase(),
        completedAt = parseIsoDateToMillis(completedAt),
        goalId = null,
        createdAt = parseIsoDateToMillis(createdAt) ?: 0L
    )
}

fun String?.toTaskPriority(): TaskPriority {
    return when (this?.lowercase()?.trim()) {
        "high" -> TaskPriority.HIGH
        "low" -> TaskPriority.LOW
        else -> TaskPriority.MEDIUM
    }
}

fun TaskPriority.toBackendString(): String {
    return when (this) {
        TaskPriority.HIGH -> "high"
        TaskPriority.MEDIUM -> "medium"
        TaskPriority.LOW -> "low"
    }
}

fun parseIsoDateToMillis(dateStr: String?): Long? {
    if (dateStr.isNullOrBlank()) return null
    return try {
        Instant.parse(dateStr).toEpochMilli()
    } catch (_: Exception) {
        try {
            OffsetDateTime.parse(dateStr).toInstant().toEpochMilli()
        } catch (_: Exception) {
            null
        }
    }
}

fun formatMillisToIsoDate(millis: Long?): String? {
    if (millis == null || millis <= 0L) return null
    return try {
        Instant.ofEpochMilli(millis).toString()
    } catch (_: Exception) {
        null
    }
}
