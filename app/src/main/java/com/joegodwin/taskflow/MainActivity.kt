package com.joegodwin.taskflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.navigation.TaskFlowNavGraph
import com.joegodwin.taskflow.core.network.RetrofitClient
import com.joegodwin.taskflow.ui.theme.TaskFlowTheme
import com.joegodwin.taskflow.ui.theme.TaskFlowThemePreferences
import com.joegodwin.taskflow.ui.theme.ThemeMode

/**
 * Single-activity entry point for the TaskFlow application.
 *
 * Hosts the root [TaskFlowNavGraph] which manages all auth and main-app navigation.
 * Initializes Retrofit with token storage at startup.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RetrofitClient.initialize(RepositoryProvider.getTokenStorage(applicationContext))
        setContent {
            val useDarkTheme = when (TaskFlowThemePreferences.mode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            TaskFlowTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    TaskFlowNavGraph(navController = navController)
                }
            }
        }
    }
}
