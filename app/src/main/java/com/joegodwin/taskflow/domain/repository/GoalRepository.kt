package com.joegodwin.taskflow.domain.repository

import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.Goal
import kotlinx.coroutines.flow.Flow

/** Contract for goal CRUD operations. */
interface GoalRepository {

    fun getGoals(): Flow<Resource<List<Goal>>>

    suspend fun refreshGoals(): Resource<List<Goal>>

    suspend fun createGoal(
        title: String,
        icon: String = "🎯",
        color: String = "#7c6af7",
        target: Int = 10,
        unit: String = "",
        dueDate: String = ""
    ): Resource<Goal>

    suspend fun incrementGoal(id: String): Resource<Goal>

    suspend fun decrementGoal(id: String): Resource<Goal>

    suspend fun updateGoal(
        id: String,
        title: String? = null,
        icon: String? = null,
        color: String? = null,
        target: Int? = null,
        current: Int? = null,
        unit: String? = null,
        dueDate: String? = null
    ): Resource<Goal>

    suspend fun deleteGoal(id: String): Resource<Unit>

    fun clearCache()
}
