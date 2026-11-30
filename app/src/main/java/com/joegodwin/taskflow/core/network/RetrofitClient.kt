package com.joegodwin.taskflow.core.network

import com.joegodwin.taskflow.core.auth.TokenStorage
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton Retrofit client for the TaskFlow application.
 *
 * Provides configured OkHttpClient with token-based authentication,
 * credential-safe header logging, and a Retrofit instance using Kotlinx Serialization.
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

    // Logs network transactions without exposing JWTs or password bodies
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.HEADERS
        redactHeader("Authorization")
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(NetworkConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(NetworkConstants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(NetworkConstants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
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
