package com.joegodwin.taskflow.core.di

import android.content.Context
import com.joegodwin.taskflow.core.auth.DataStoreTokenStorage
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
    private var taskRepository: TaskRepository? = null

    @Volatile
    private var goalRepository: GoalRepository? = null

    @Volatile
    private var authRepository: AuthRepository? = null

    fun getAuthRepository(context: Context): AuthRepository {
        return authRepository ?: synchronized(this) {
            authRepository ?: run {
                val tokenStorage = DataStoreTokenStorage(context.applicationContext)
                RetrofitClient.initialize(tokenStorage)
                val authApi = RetrofitClient.createApi<AuthApi>()
                AuthRepositoryImpl(
                    authApi = authApi,
                    tokenStorage = tokenStorage
                ).also { authRepository = it }
            }
        }
    }

    fun getTaskRepository(context: Context): TaskRepository {
        return taskRepository ?: synchronized(this) {
            taskRepository ?: run {
                val tokenStorage = DataStoreTokenStorage(context.applicationContext)
                RetrofitClient.initialize(tokenStorage)
                val taskApi = RetrofitClient.createApi<TaskApi>()
                TaskRepositoryImpl(
                    taskApi = taskApi,
                    tokenStorage = tokenStorage
                ).also { taskRepository = it }
            }
        }
    }

    fun getGoalRepository(context: Context): GoalRepository {
        return goalRepository ?: synchronized(this) {
            goalRepository ?: run {
                val tokenStorage = DataStoreTokenStorage(context.applicationContext)
                RetrofitClient.initialize(tokenStorage)
                val goalApi = RetrofitClient.createApi<GoalApi>()
                GoalRepositoryImpl(
                    goalApi = goalApi,
                    tokenStorage = tokenStorage
                ).also { goalRepository = it }
            }
        }
    }

    fun clearAllCaches(context: Context) {
        taskRepository?.clearCache()
        goalRepository?.clearCache()
    }
}
