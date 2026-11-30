package com.joegodwin.taskflow.feature.auth.splash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.joegodwin.taskflow.core.auth.DataStoreTokenStorage
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.navigation.MAIN_GRAPH_ROUTE
import com.joegodwin.taskflow.core.navigation.Screen
import com.joegodwin.taskflow.core.network.RetrofitClient
import com.joegodwin.taskflow.data.repository.AuthRepositoryImpl

/**
 * Splash screen — determines auth state and routes accordingly.
 * UI will be implemented from the Stitch design in the Auth implementation phase.
 * Navigation logic: unauthenticated → Login, authenticated → Home.
 */
@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val tokenStorage = DataStoreTokenStorage(context)
        val token = tokenStorage.getToken()
        if (token.isNullOrEmpty()) {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        } else {
            val authRepository = AuthRepositoryImpl(
                RetrofitClient.createApi(),
                tokenStorage
            )
            when (authRepository.getCurrentUser()) {
                is Resource.Success -> {
                    navController.navigate(MAIN_GRAPH_ROUTE) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
                else -> {
                    tokenStorage.clearToken()
                    RepositoryProvider.clearAllCaches(context)
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "TaskFlow", style = MaterialTheme.typography.headlineLarge)
    }
}
