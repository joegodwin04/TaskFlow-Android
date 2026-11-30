package com.joegodwin.taskflow.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.joegodwin.taskflow.domain.repository.AuthRepository
import com.joegodwin.taskflow.domain.repository.TaskRepository

class LoginViewModelFactory(
    private val authRepository: AuthRepository,
    private val taskRepository: TaskRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(authRepository, taskRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
