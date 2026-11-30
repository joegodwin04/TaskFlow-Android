package com.joegodwin.taskflow.core.network.api

import com.joegodwin.taskflow.data.model.auth.AuthResponseDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordRequestDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordResponseDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordStep1RequestDto
import com.joegodwin.taskflow.data.model.auth.ForgotPasswordStep2RequestDto
import com.joegodwin.taskflow.data.model.auth.GenericMessageResponseDto
import com.joegodwin.taskflow.data.model.auth.LoginRequestDto
import com.joegodwin.taskflow.data.model.auth.MeResponseDto
import com.joegodwin.taskflow.data.model.auth.RegisterRequestDto
import com.joegodwin.taskflow.data.model.auth.ResetPasswordRequestDto
import com.joegodwin.taskflow.data.model.auth.VerifySecurityAnswerRequestDto
import com.joegodwin.taskflow.data.model.auth.VerifySecurityAnswerResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Retrofit API interface for Authentication.
 * Routes directly map to the backend Express server.
 */
interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>

    @POST("api/auth/signup")
    suspend fun register(@Body request: RegisterRequestDto): Response<AuthResponseDto>

    @POST("api/auth/forgot-password/step1")
    suspend fun forgotPasswordStep1(@Body request: ForgotPasswordStep1RequestDto): Response<ForgotPasswordResponseDto>

    @POST("api/auth/forgot-password/step2")
    suspend fun forgotPasswordStep2(@Body request: ForgotPasswordStep2RequestDto): Response<GenericMessageResponseDto>

    @POST("api/auth/forgot-password/step1")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequestDto): Response<ForgotPasswordResponseDto>

    @POST("api/auth/verify-security-answer")
    suspend fun verifySecurityAnswer(@Body request: VerifySecurityAnswerRequestDto): Response<VerifySecurityAnswerResponseDto>

    @POST("api/auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequestDto): Response<GenericMessageResponseDto>

    @POST("api/auth/guest")
    suspend fun guest(): Response<AuthResponseDto>

    @GET("api/auth/me")
    suspend fun getCurrentUser(): Response<MeResponseDto>
}
