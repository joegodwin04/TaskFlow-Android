package com.joegodwin.taskflow.core.network

import com.joegodwin.taskflow.core.common.Resource
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/**
 * Utility to safely execute an API call and map it to a domain [Resource].
 * Parses common HTTP errors (400, 401, 404, 500) and extracts the error message
 * from the backend JSON response if available.
 */
suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): Resource<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Resource.Success(body)
            } else {
                Resource.Error("Empty response from server")
            }
        } else {
            // Attempt to parse the error message from the backend
            // The backend returns { "message": "error description" }
            val errorBodyString = response.errorBody()?.string()
            val parsedMessage = parseErrorMessage(errorBodyString)
            val fallbackMessage = when (response.code()) {
                401 -> "Session expired. Please log in again."
                429 -> "Too many requests. Please wait a moment and try again."
                502, 503, 504 -> "Server is temporarily unavailable or waking up. Please try again."
                in 500..599 -> "Server error (${response.code()}). Please try again."
                else -> response.message().takeIf { it.isNotBlank() } ?: "An unknown error occurred"
            }
            Resource.Error(parsedMessage ?: fallbackMessage)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: SocketTimeoutException) {
        Resource.Error("Server took too long to respond. It may be waking up — please try again.")
    } catch (e: UnknownHostException) {
        Resource.Error("Unable to reach server (DNS lookup failed). Check your internet connection.")
    } catch (e: SSLException) {
        Resource.Error("Secure connection to server failed. Check your device date/time or network.")
    } catch (e: IOException) {
        Resource.Error("Couldn't reach server. Check your internet connection.")
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "An unexpected error occurred")
    }
}

private fun parseErrorMessage(errorBodyString: String?): String? {
    if (errorBodyString.isNullOrBlank()) return null
    return try {
        val parsed = try {
            org.json.JSONObject(errorBodyString).optString("message").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
        parsed ?: run {
            val match = "\"message\"\\s*:\\s*\"([^\"]+)\"".toRegex().find(errorBodyString)
            match?.groups?.get(1)?.value
        }
    } catch (_: Exception) {
        null
    }
}
