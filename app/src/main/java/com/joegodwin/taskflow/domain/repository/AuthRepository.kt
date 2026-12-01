package com.joegodwin.taskflow.domain.repository

import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.User

/**
 * Contract for authentication operations.
 * The data layer provides the concrete implementation backed by the remote API.
 */
interface AuthRepository {

    suspend fun login(email: String, password: String, remember: Boolean = false): Resource<User>

    suspend fun register(
        name: String,
        email: String,
        password: String,
        securityQuestion: String,
        securityAnswer: String,
        username: String? = null
    ): Resource<User>

    suspend fun getSecurityQuestion(email: String): Resource<String>

    suspend fun resetPassword(
        email: String,
        securityAnswer: String,
        newPassword: String
    ): Resource<Unit>

    suspend fun forgotPassword(email: String): Resource<String>

    suspend fun verifySecurityAnswer(email: String, securityAnswer: String): Resource<String>

    suspend fun resetPassword(token: String, newPassword: String): Resource<Unit>

    suspend fun guest(): Resource<User>

    suspend fun logout(): Resource<Unit>

    suspend fun getCurrentUser(forceRefresh: Boolean = false): Resource<User>
}
