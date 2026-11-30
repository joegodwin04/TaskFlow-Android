package com.joegodwin.taskflow.core.auth

import kotlinx.coroutines.flow.Flow

/**
 * Interface defining local authentication token storage operations.
 * Separated from specific implementation details (e.g. DataStore) to
 * remain testable and decoupled from the UI and Network layers.
 */
interface TokenStorage {
    
    /**
     * Persists the given JWT token.
     */
    suspend fun saveToken(token: String)

    /**
     * Retrieves the current JWT token, or null if none exists.
     * Useful for one-time reads (e.g. attaching to a Retrofit request).
     */
    suspend fun getToken(): String?

    /**
     * Removes the JWT token from storage.
     */
    suspend fun clearToken()

    /**
     * Observes the JWT token.
     * Emits null when cleared, and emits the token string when saved.
     */
    fun observeToken(): Flow<String?>
}
