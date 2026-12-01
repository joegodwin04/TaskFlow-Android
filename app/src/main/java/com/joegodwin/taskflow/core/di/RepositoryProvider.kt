package com.joegodwin.taskflow.core.di

import android.content.Context
import com.joegodwin.taskflow.core.auth.DataStoreTokenStorage
import com.joegodwin.taskflow.core.auth.TokenStorage
import com.joegodwin.taskflow.core.network.RetrofitClient
import com.joegodwin.taskflow.core.network.api.AuthApi
import com.joegodwin.taskflow.core.network.api.GoalApi
import com.joegodwin.taskflow.core.network.api.TaskApi
import com.joegodwin.taskflow.data.repository.AuthRepositoryImpl
import com.joegodwin.taskflow.data.repository.GoalRepositoryImpl
import com.joegodwin.taskflow.data.repository.TaskRepositoryImpl
import com.joegodwin.taskflow.domain.repository.AuthRepository
import com.joegodwin.taskflow.domain.repository.GoalRepository
import com.joegodwin.taskflow.domain.repository.TaskRepository

/**
 * Lightweight Service Locator / Repository Provider.
 * Provides shared singleton repository instances to ViewModels.
 */
object RepositoryProvider {

    @Volatile
    private var tokenStorage: TokenStorage? = null

    @Volatile
    private var taskRepository: TaskRepository? = null

    @Volatile
    private var goalRepository: GoalRepository? = null

    @Volatile
    private var authRepository: AuthRepository? = null

    fun getTokenStorage(context: Context): TokenStorage {
        return tokenStorage ?: synchronized(this) {
            tokenStorage ?: DataStoreTokenStorage(context.applicationContext).also {
                tokenStorage = it
                RetrofitClient.initialize(it)
            }
        }
    }

    fun getAuthRepository(context: Context): AuthRepository {
        return authRepository ?: synchronized(this) {
            authRepository ?: run {
                val storage = getTokenStorage(context)
                val authApi = RetrofitClient.createApi<AuthApi>()
                AuthRepositoryImpl(
                    authApi = authApi,
                    tokenStorage = storage
                ).also { authRepository = it }
            }
        }
    }

    fun getTaskRepository(context: Context): TaskRepository {
        return taskRepository ?: synchronized(this) {
            taskRepository ?: run {
                val storage = getTokenStorage(context)
                val taskApi = RetrofitClient.createApi<TaskApi>()
                TaskRepositoryImpl(
                    taskApi = taskApi,
                    tokenStorage = storage
                ).also { taskRepository = it }
            }
        }
    }

    fun getGoalRepository(context: Context): GoalRepository {
        return goalRepository ?: synchronized(this) {
            goalRepository ?: run {
                val storage = getTokenStorage(context)
                val goalApi = RetrofitClient.createApi<GoalApi>()
                GoalRepositoryImpl(
                    goalApi = goalApi,
                    tokenStorage = storage
                ).also { goalRepository = it }
            }
        }
    }

    fun clearAllCaches(context: Context) {
        taskRepository?.clearCache()
        goalRepository?.clearCache()
    }
}
