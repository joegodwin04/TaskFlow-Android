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
class DataStoreTokenStorage(private val context: Context) : TokenStorage {

    companion object {
        private val JWT_TOKEN_KEY = stringPreferencesKey("jwt_token")
    }

    override suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[JWT_TOKEN_KEY] = token
        }
    }

    override suspend fun getToken(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[JWT_TOKEN_KEY]
    }

    override suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(JWT_TOKEN_KEY)
        }
    }

    override fun observeToken(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[JWT_TOKEN_KEY]
        }
    }
}
