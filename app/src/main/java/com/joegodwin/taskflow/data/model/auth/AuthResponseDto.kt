package com.joegodwin.taskflow.data.model.auth

import kotlinx.serialization.Serializable

/**
 * Top-level wrapper returned by POST /api/auth/login and POST /api/auth/signup.
 * Backend shape: { "token": "...", "user": { ... } }
 */
@Serializable
data class AuthResponseDto(
    val token: String,
    val user: UserDto,
    val message: String? = null
)

/**
 * Nested user object present in both auth responses and GET /api/auth/me.
 * id is a UUID string (not an Int).
 * username does not exist in the backend — omitted.
 */
@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val bio: String? = null,
    val avatar: String? = null,
    val joinDate: String? = null,
    val premium: Boolean = false,
    val isGuest: Boolean = false,
    val isVerified: Boolean = false,
    val securityQuestion: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * Top-level wrapper returned by GET /api/auth/me.
 * Backend shape: { "user": { ... } }
 */
@Serializable
data class MeResponseDto(
    val user: UserDto
)

/**
 * Response for POST /api/auth/forgot-password/step1.
 * Backend returns: { "securityQuestion": "..." } — no email field.
 */
@Serializable
data class ForgotPasswordResponseDto(
    val securityQuestion: String
)

@Serializable
data class VerifySecurityAnswerResponseDto(
    val message: String,
    val resetToken: String
)

@Serializable
data class GenericMessageResponseDto(
    val message: String
)
