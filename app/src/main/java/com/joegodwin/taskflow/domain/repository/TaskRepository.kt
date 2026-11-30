package com.joegodwin.taskflow.domain.repository

import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.domain.model.TaskPriority
import kotlinx.coroutines.flow.Flow

/**
 * Contract for task CRUD and query operations.
 * Returns Flow where the consumer needs live updates, and Resource for one-shot operations.
 */
interface TaskRepository {

    fun getTasks(): Flow<Resource<List<Task>>>

    suspend fun refreshTasks(): Resource<List<Task>>

    fun getTasksByGoal(goalId: String): Flow<Resource<List<Task>>>

    suspend fun getTaskById(id: String): Resource<Task>

    suspend fun createTask(
        title: String,
        description: String?,
        dueDate: Long?,
        priority: TaskPriority,
        goalId: String?
    ): Resource<Task>

    suspend fun updateTask(task: Task): Resource<Task>

    suspend fun deleteTask(id: String): Resource<Unit>

    suspend fun toggleTaskCompletion(id: String): Resource<Task>

    fun clearCache()
}
