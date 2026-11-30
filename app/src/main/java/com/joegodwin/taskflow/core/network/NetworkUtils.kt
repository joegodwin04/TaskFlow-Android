package com.joegodwin.taskflow.core.network

import com.joegodwin.taskflow.core.common.Resource
import retrofit2.Response
import java.io.IOException

/**
 * Utility to safely execute an API call and map it to a domain [Resource].
 * Parses common HTTP errors (400, 401, 404, 500) and extracts the error message
 * from the backend JSON response if available.
 */
suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): com.joegodwin.taskflow.core.common.Resource<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                com.joegodwin.taskflow.core.common.Resource.Success(body)
            } else {
                com.joegodwin.taskflow.core.common.Resource.Error("Empty response from server")
            }
        } else {
            // Attempt to parse the error message from the backend
            // The backend returns { "message": "error description" }
            val errorBodyString = response.errorBody()?.string()
            val errorMessage = try {
                if (!errorBodyString.isNullOrBlank()) {
                    val parsed = try {
                        org.json.JSONObject(errorBodyString).optString("message").takeIf { it.isNotBlank() }
                    } catch (_: Exception) {
                        null
                    }
                    parsed ?: run {
                        val match = "\"message\"\\s*:\\s*\"([^\"]+)\"".toRegex().find(errorBodyString)
                        match?.groups?.get(1)?.value ?: errorBodyString
                    }
                } else {
                    response.message()
                }
            } catch (e: Exception) {
                response.message()
            }
            Resource.Error(
                if (errorMessage.isNullOrBlank()) "An unknown error occurred" else errorMessage
            )
        }
    } catch (e: IOException) {
        com.joegodwin.taskflow.core.common.Resource.Error("Couldn't reach server. Check your internet connection.")
    } catch (e: Exception) {
        com.joegodwin.taskflow.core.common.Resource.Error(e.localizedMessage ?: "An unexpected error occurred")
    }
}
