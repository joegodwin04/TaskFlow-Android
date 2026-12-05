package com.joegodwin.taskflow.feature.auth.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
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
import com.joegodwin.taskflow.core.ui.components.TaskFlowCard
import com.joegodwin.taskflow.core.ui.components.TaskFlowPrimaryButton
import com.joegodwin.taskflow.ui.theme.Spacing
import kotlinx.coroutines.launch

/**
 * Splash Screen — Paper Editorial Refined layout.
 * Preserves session validation logic: missing token -> Login, valid token -> Home,
 * transient connection error -> Retry without clearing stored token.
 */
@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = Spacing.screenHorizontal),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "TaskFlow",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "Calm, deliberate progress.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(Spacing.xl))

            if (connectionError == null) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(32.dp)
                )
            } else {
                TaskFlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MaterialTheme.colorScheme.error,
                    contentPadding = Spacing.lg
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Couldn't reach server",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Spacing.xs))
                        Text(
                            text = connectionError ?: "Unable to verify session",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(Spacing.md))
                        TaskFlowPrimaryButton(
                            text = "Try again",
                            onClick = { retryCount++ }
                        )
                        Spacer(modifier = Modifier.height(Spacing.sm))
                        TextButton(
                            onClick = {
                                scope.launch {
                                    RepositoryProvider.getAuthRepository(context).logout()
                                    RepositoryProvider.clearAllCaches(context)
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Splash.route) { inclusive = true }
                                    }
                                }
                            }
                        ) {
                            Text(
                                text = "Use another account",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
