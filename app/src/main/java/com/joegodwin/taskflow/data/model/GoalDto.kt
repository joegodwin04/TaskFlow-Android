package com.joegodwin.taskflow.data.model

import com.joegodwin.taskflow.domain.model.Goal
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for Goal as returned by the TaskFlow Express API.
 * Matches the Sequelize model defined in Todo-app/server/models/Goal.js.
 */
@Serializable
data class GoalDto(
    @SerialName("id") val id: String,
    @SerialName("userId") val userId: String = "",
    @SerialName("title") val title: String,
    @SerialName("icon") val icon: String = "🎯",
    @SerialName("color") val color: String = "#7c6af7",
    @SerialName("target") val target: Int = 10,
    @SerialName("current") val current: Int = 0,
    @SerialName("unit") val unit: String = "",
    @SerialName("dueDate") val dueDate: String? = null,
    @SerialName("createdAt") val createdAt: String? = null,
    @SerialName("updatedAt") val updatedAt: String? = null
)

/** Request payload for POST /api/goals */
@Serializable
data class CreateGoalRequestDto(
    @SerialName("title") val title: String,
    @SerialName("icon") val icon: String = "🎯",
    @SerialName("color") val color: String = "#7c6af7",
    @SerialName("target") val target: Int = 10,
    @SerialName("unit") val unit: String = "",
    @SerialName("dueDate") val dueDate: String = ""
)

/** Request payload for PUT /api/goals/:id */
@Serializable
data class UpdateGoalRequestDto(
    @SerialName("increment") val increment: Int? = null,
    @SerialName("decrement") val decrement: Int? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("icon") val icon: String? = null,
    @SerialName("color") val color: String? = null,
    @SerialName("target") val target: Int? = null,
    @SerialName("current") val current: Int? = null,
    @SerialName("unit") val unit: String? = null,
    @SerialName("dueDate") val dueDate: String? = null
)

fun GoalDto.toDomain(): Goal {
    return Goal(
        id = id,
        title = title,
        icon = icon.ifBlank { "🎯" },
        color = color.ifBlank { "#7c6af7" },
        target = target,
        current = current,
        unit = unit,
        dueDate = dueDate?.takeIf { it.isNotBlank() },
        createdAt = parseIsoDateToMillis(createdAt) ?: 0L
    )
}
