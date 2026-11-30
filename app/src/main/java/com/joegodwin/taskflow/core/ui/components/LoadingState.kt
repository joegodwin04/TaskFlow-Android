package com.joegodwin.taskflow.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Standardised full-screen or centered loading state.
 */
@Composable
fun LoadingState(
    modifier: Modifier = Modifier,
    isFullScreen: Boolean = true
) {
    Box(
        modifier = if (isFullScreen) modifier.fillMaxSize() else modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary
        )
    }
}
