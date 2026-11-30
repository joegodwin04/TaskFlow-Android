package com.joegodwin.taskflow.core.network.api

import com.joegodwin.taskflow.data.model.CreateGoalRequestDto
import com.joegodwin.taskflow.data.model.GoalDto
import com.joegodwin.taskflow.data.model.UpdateGoalRequestDto
import com.joegodwin.taskflow.data.model.auth.GenericMessageResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Retrofit API interface for Goals CRUD operations.
 * Routes directly map to Todo-app/server/routes/goals.js.
 */
interface GoalApi {

    @GET("api/goals")
    suspend fun getGoals(): Response<List<GoalDto>>

    @POST("api/goals")
    suspend fun createGoal(@Body request: CreateGoalRequestDto): Response<GoalDto>

    @PUT("api/goals/{id}")
    suspend fun updateGoal(
        @Path("id") id: String,
        @Body request: UpdateGoalRequestDto
    ): Response<GoalDto>

    @DELETE("api/goals/{id}")
    suspend fun deleteGoal(@Path("id") id: String): Response<GenericMessageResponseDto>
}
