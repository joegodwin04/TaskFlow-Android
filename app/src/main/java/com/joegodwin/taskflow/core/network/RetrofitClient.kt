package com.joegodwin.taskflow.core.network

import com.joegodwin.taskflow.core.auth.TokenStorage
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException

/**
 * Singleton Retrofit client for the TaskFlow application.
 *
 * Provides configured OkHttpClient with token-based authentication,
 * limited transient GET retries, credential-safe header logging, and
 * a Retrofit instance using Kotlinx Serialization.
 */
object RetrofitClient {

    @Volatile
    private var tokenStorage: TokenStorage? = null

    /**
     * Initializes the client with a [TokenStorage] instance to attach JWT tokens
     * to authenticated requests.
     */
    fun initialize(storage: TokenStorage) {
        tokenStorage = storage
    }

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    // Interceptor to securely attach Bearer token to protected endpoints
    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val token = tokenStorage?.let {
            runBlocking { it.getToken() }
        }
        val requestBuilder = original.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }
        val response = chain.proceed(requestBuilder.build())
        if (response.code == 401) {
            tokenStorage?.let {
                runBlocking { it.clearToken() }
            }
        }
        response
    }

    // Retries idempotent GET requests once for transient gateway/timeout/socket errors only.
    // Never retries mutations (POST/PUT/PATCH/DELETE) or auth/client errors (4xx).
    private val transientGetRetryInterceptor = Interceptor { chain ->
        val request = chain.request()
        val isIdempotentGet = request.method.equals("GET", ignoreCase = true)
        if (!isIdempotentGet) {
            return@Interceptor chain.proceed(request)
        }

        var lastException: IOException? = null
        for (attempt in 0..NetworkConstants.MAX_TRANSIENT_GET_RETRIES) {
            try {
                val response = chain.proceed(request)
                if (!isTransientGatewayError(response) || attempt >= NetworkConstants.MAX_TRANSIENT_GET_RETRIES) {
                    return@Interceptor response
                }
                response.close()
            } catch (e: IOException) {
                if (!isRetryableIoException(e) || attempt >= NetworkConstants.MAX_TRANSIENT_GET_RETRIES) {
                    throw e
                }
                lastException = e
            }

            try {
                Thread.sleep(NetworkConstants.RETRY_BACKOFF_MS)
            } catch (interrupted: InterruptedException) {
                Thread.currentThread().interrupt()
                throw lastException ?: IOException("Request interrupted during retry backoff", interrupted)
            }
        }
        throw lastException ?: IOException("Request failed")
    }

    private fun isTransientGatewayError(response: Response): Boolean {
        return response.code == 502 || response.code == 503 || response.code == 504
    }

    private fun isRetryableIoException(exception: IOException): Boolean {
        if (exception is SSLException) return false
        return exception is SocketTimeoutException ||
            exception is ConnectException ||
            exception is SocketException ||
            exception is EOFException
    }

    // Logs network transactions without exposing JWTs or password bodies
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.HEADERS
        redactHeader("Authorization")
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(transientGetRetryInterceptor)
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(NetworkConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(NetworkConstants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(NetworkConstants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(NetworkConstants.CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(NetworkConstants.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    // Generic helper to create API instances
    inline fun <reified T> createApi(): T {
        return retrofit.create(T::class.java)
    }
}
