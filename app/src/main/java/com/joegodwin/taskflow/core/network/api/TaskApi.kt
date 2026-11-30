package com.joegodwin.taskflow.core.network.api

import com.joegodwin.taskflow.data.model.CreateTaskRequestDto
import com.joegodwin.taskflow.data.model.TaskDto
import com.joegodwin.taskflow.data.model.UpdateTaskRequestDto
import com.joegodwin.taskflow.data.model.auth.GenericMessageResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Retrofit API interface for Tasks CRUD operations.
 * Routes directly map to Todo-app/server/routes/tasks.js.
 */
interface TaskApi {

    /**
     * GET /api/tasks — fetch all tasks for the authenticated user
     */
    @GET("api/tasks")
    suspend fun getTasks(): Response<List<TaskDto>>

    /**
     * POST /api/tasks — create a new task
     */
    @POST("api/tasks")
    suspend fun createTask(@Body request: CreateTaskRequestDto): Response<TaskDto>

    /**
     * PUT /api/tasks/:id — update a task (e.g. toggle completed, edit text)
     */
    @PUT("api/tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: String,
        @Body request: UpdateTaskRequestDto
    ): Response<TaskDto>

    /**
     * DELETE /api/tasks/:id — delete a single task
     */
    @DELETE("api/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String): Response<GenericMessageResponseDto>
}
