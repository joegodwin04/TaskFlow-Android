package com.joegodwin.taskflow.feature.auth.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.navigation.MAIN_GRAPH_ROUTE
import com.joegodwin.taskflow.core.navigation.Screen
import kotlinx.coroutines.launch

/**
 * Splash screen — determines auth state and routes accordingly.
 * Navigation logic: unauthenticated or rejected (401) → Login,
 * authenticated → Home, transient connection errors → retry without wiping saved token.
 */
@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var retryCount by remember { mutableIntStateOf(0) }
    var connectionError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(retryCount) {
        connectionError = null
        val tokenStorage = RepositoryProvider.getTokenStorage(context)
        val token = tokenStorage.getToken()
        if (token.isNullOrEmpty()) {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        } else {
            val authRepository = RepositoryProvider.getAuthRepository(context)
            when (val result = authRepository.getCurrentUser(forceRefresh = true)) {
                is Resource.Success -> {
                    navController.navigate(MAIN_GRAPH_ROUTE) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
                is Resource.Error -> {
                    // Only redirect immediately to Login if the interceptor cleared the token (HTTP 401).
                    // Preserve the stored token on transient timeouts/network/5xx errors.
                    if (tokenStorage.getToken().isNullOrBlank()) {
                        RepositoryProvider.clearAllCaches(context)
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    } else {
                        connectionError = result.message
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "TaskFlow", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(16.dp))
            if (connectionError != null) {
                Text(
                    text = connectionError!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { retryCount++ }) {
                    Text(text = "Retry")
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            RepositoryProvider.getAuthRepository(context).logout()
                            RepositoryProvider.clearAllCaches(context)
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                ) {
                    Text(text = "Sign in again")
                }
            } else {
                CircularProgressIndicator()
            }
        }
    }
}
