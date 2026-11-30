
package com.joegodwin.taskflow.core.network

/**
 * Central location for network configuration constants.
 *
 * Connects the Android application to the deployed TaskFlow backend.
 */
object NetworkConstants {

    // Replace this with your actual Render backend URL
    const val BASE_URL = "https://taskflow-backend-t2h0.onrender.com/"

    const val CONNECT_TIMEOUT_SECONDS = 60L
    const val READ_TIMEOUT_SECONDS = 60L
    const val WRITE_TIMEOUT_SECONDS = 60L
}
