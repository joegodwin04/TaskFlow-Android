package com.joegodwin.taskflow.data.model.auth

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
    val remember: Boolean = false
)

@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
    val securityQuestion: String,
    val securityAnswer: String,
    val username: String? = null
)

@Serializable
data class ForgotPasswordRequestDto(
    val email: String
)

@Serializable
data class ForgotPasswordStep1RequestDto(
    val email: String
)

@Serializable
data class ForgotPasswordStep2RequestDto(
    val email: String,
    val securityAnswer: String,
    val newPassword: String
)

@Serializable
data class VerifySecurityAnswerRequestDto(
    val email: String,
    val securityAnswer: String
)

@Serializable
data class ResetPasswordRequestDto(
    val resetToken: String,
    val newPassword: String
)
