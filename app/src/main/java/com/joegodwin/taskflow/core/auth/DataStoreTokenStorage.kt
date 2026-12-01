package com.joegodwin.taskflow.core.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Extension property to instantiate the DataStore singleton safely
private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

/**
 * AndroidX DataStore implementation for [TokenStorage].
 * Exclusively used to securely persist JWT authentication tokens locally.
 */
class DataStoreTokenStorage(context: Context) : TokenStorage {

    private val appContext = context.applicationContext

    @Volatile
    private var hasCachedToken = false

    @Volatile
    private var cachedToken: String? = null

    companion object {
        private val JWT_TOKEN_KEY = stringPreferencesKey("jwt_token")
    }

    override suspend fun saveToken(token: String) {
        appContext.dataStore.edit { preferences ->
            preferences[JWT_TOKEN_KEY] = token
        }
        cachedToken = token
        hasCachedToken = true
    }

    override suspend fun getToken(): String? {
        if (hasCachedToken) {
            return cachedToken
        }
        val preferences = appContext.dataStore.data.first()
        val token = preferences[JWT_TOKEN_KEY]
        cachedToken = token
        hasCachedToken = true
        return token
    }

    override suspend fun clearToken() {
        appContext.dataStore.edit { preferences ->
            preferences.remove(JWT_TOKEN_KEY)
        }
        cachedToken = null
        hasCachedToken = true
    }

    override fun observeToken(): Flow<String?> {
        return appContext.dataStore.data.map { preferences ->
            preferences[JWT_TOKEN_KEY]
        }
    }
}
