package com.joegodwin.taskflow.core.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.paperColors

/**
 * Calm Paper Editorial loading indicator with optional editorial skeleton list rows (`.sk`).
 */
@Composable
fun LoadingState(
    modifier: Modifier = Modifier,
    isFullScreen: Boolean = true,
    showSkeleton: Boolean = false
) {
    if (showSkeleton) {
        val transition = rememberInfiniteTransition(label = "paperSkeleton")
        val alpha by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000),
                repeatMode = RepeatMode.Reverse
            ),
            label = "paperSkeletonAlpha"
        )
        Column(
            modifier = (if (isFullScreen) modifier.fillMaxSize() else modifier.fillMaxWidth())
                .padding(Spacing.md)
                .alpha(alpha)
        ) {
            repeat(3) { index ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(MaterialTheme.paperColors.line)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.70f)
                                .height(11.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.paperColors.line)
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.40f)
                                .height(11.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.paperColors.line)
                        )
                    }
                }
                if (index < 2) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.paperColors.line)
                }
            }
        }
    } else {
        Box(
            modifier = if (isFullScreen) modifier.fillMaxSize() else modifier,
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.5.dp
            )
        }
    }
}
