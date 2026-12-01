
package com.joegodwin.taskflow.core.network

/**
 * Central location for network configuration constants.
 *
 * Connects the Android application to the deployed TaskFlow backend.
 */
object NetworkConstants {

    const val BASE_URL = "https://taskflow-android.onrender.com/"

    // Render + serverless PostgreSQL (Neon) wakeups can take 20-40s on cold starts,
    // while unreachable sockets should fail sooner than 60s.
    const val CONNECT_TIMEOUT_SECONDS = 25L
    const val READ_TIMEOUT_SECONDS = 45L
    const val WRITE_TIMEOUT_SECONDS = 30L
    const val CALL_TIMEOUT_SECONDS = 90L

    // Only idempotent GET requests are retried on transient network/5xx errors.
    const val MAX_TRANSIENT_GET_RETRIES = 1
    const val RETRY_BACKOFF_MS = 1000L
}
