package com.joegodwin.taskflow.feature.focus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.ui.theme.ChartPurple
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.StOnSurface
import com.joegodwin.taskflow.ui.theme.StOnSurfaceVariant
import com.joegodwin.taskflow.ui.theme.StOutlineVariant
import com.joegodwin.taskflow.ui.theme.StPrimary
import com.joegodwin.taskflow.ui.theme.StSurface
import com.joegodwin.taskflow.ui.theme.StSurfaceContainer
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHigh
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHighest
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerLow
import com.joegodwin.taskflow.ui.theme.StTertiary
import com.joegodwin.taskflow.ui.theme.StTextMuted

@Composable
fun FocusScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: FocusViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current

    // Sync timer with elapsedRealtime whenever screen resumes from background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.syncWithClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.completionMessage) {
        if (uiState.completionMessage != null) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val accentColor = when (uiState.mode) {
        FocusMode.FOCUS -> StPrimary
        FocusMode.SHORT_BREAK -> StTertiary
        FocusMode.LONG_BREAK -> ChartPurple
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 72.dp, bottom = Spacing.xl, start = Spacing.md, end = Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Mode selector ────────────────────────────────────────────────
            ModeSelectorRow(
                selectedMode = uiState.mode,
                accentColor = accentColor,
                onSelectMode = viewModel::selectMode
            )

            Spacer(Modifier.height(Spacing.md))

            // ── Completion banner ────────────────────────────────────────────
            AnimatedVisibility(
                visible = uiState.completionMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                uiState.completionMessage?.let { message ->
                    CompletionBanner(
                        message = message,
                        accentColor = accentColor,
                        onDismiss = viewModel::dismissCompletionMessage,
                        modifier = Modifier.padding(bottom = Spacing.md)
                    )
                }
            }

            Spacer(Modifier.height(Spacing.sm))

            // ── Circular countdown timer ─────────────────────────────────────
            CircularCountdownTimer(
                formattedTime = uiState.formattedTime,
                progress = uiState.progress,
                modeLabel = uiState.mode.label.uppercase(),
                statusLabel = when {
                    uiState.isTimerRunning -> "In progress"
                    uiState.hasStarted -> "Paused"
                    else -> "${uiState.selectedDurationMinutes} min session"
                },
                accentColor = accentColor
            )

            Spacer(Modifier.height(Spacing.lg))

            // ── Duration presets (customizable when idle) ────────────────────
            DurationPresetRow(
                presets = uiState.mode.presetMinutes,
                selectedMinutes = uiState.selectedDurationMinutes,
                enabled = !uiState.isTimerRunning,
                accentColor = accentColor,
                onSelectDuration = viewModel::selectDuration
            )

            Spacer(Modifier.height(Spacing.lg))

            // ── Primary Controls: Start/Pause + Reset ────────────────────────
            TimerControlsRow(
                isRunning = uiState.isTimerRunning,
                hasStarted = uiState.hasStarted,
                accentColor = accentColor,
                onToggleStartPause = viewModel::toggleStartPause,
                onReset = viewModel::resetTimer
            )

            Spacer(Modifier.height(Spacing.xl))

            // ── Session stats card ───────────────────────────────────────────
            FocusSessionStatsCard(
                completedSessions = uiState.completedSessions,
                totalFocusMinutes = uiState.totalFocusMinutes,
                accentColor = accentColor
            )
        }

        // ── Fixed top-bar ────────────────────────────────────────────────────
        FocusTopBar(
            onNavigateBack = onNavigateBack,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun FocusTopBar(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(StSurfaceContainerHigh.copy(alpha = 0.92f))
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = StOnSurface,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(Spacing.xs))
        Text(
            text = "Focus Timer",
            style = MaterialTheme.typography.headlineSmall,
            color = StOnSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ModeSelectorRow(
    selectedMode: FocusMode,
    accentColor: Color,
    onSelectMode: (FocusMode) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = StSurfaceContainerLow,
        border = BorderStroke(1.dp, StOutlineVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FocusMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) accentColor.copy(alpha = 0.18f)
                            else Color.Transparent
                        )
                        .clickable { onSelectMode(mode) }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) accentColor else StOnSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CircularCountdownTimer(
    formattedTime: String,
    progress: Float,
    modeLabel: String,
    statusLabel: String,
    accentColor: Color
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 250),
        label = "timerProgress"
    )

    Box(
        modifier = Modifier.size(264.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            // Background track
            drawArc(
                color = StSurfaceContainerHighest,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            // Outer subtle glow arc
            drawArc(
                color = accentColor.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth + 8.dp.toPx(), cap = StrokeCap.Round)
            )
            // Active progress arc
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = modeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = StOnSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.bodySmall,
                color = StOnSurfaceVariant
            )
        }
    }
}

@Composable
private fun DurationPresetRow(
    presets: List<Int>,
    selectedMinutes: Int,
    enabled: Boolean,
    accentColor: Color,
    onSelectDuration: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (enabled) "Session Duration" else "Duration locked while running",
            style = MaterialTheme.typography.labelMedium,
            color = StTextMuted
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            presets.forEach { minutes ->
                val isSelected = minutes == selectedMinutes
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = when {
                        isSelected -> accentColor.copy(alpha = 0.2f)
                        else -> StSurfaceContainer
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) accentColor else StOutlineVariant.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(enabled = enabled) { onSelectDuration(minutes) }
                ) {
                    Text(
                        text = "${minutes}m",
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            !enabled && !isSelected -> StTextMuted.copy(alpha = 0.5f)
                            isSelected -> accentColor
                            else -> StOnSurfaceVariant
                        },
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimerControlsRow(
    isRunning: Boolean,
    hasStarted: Boolean,
    accentColor: Color,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onToggleStartPause,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = StOnSurface
            ),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(
                    id = if (isRunning) R.drawable.ic_pause else R.drawable.ic_play_arrow
                ),
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = when {
                    isRunning -> "Pause"
                    hasStarted -> "Resume"
                    else -> "Start"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        OutlinedButton(
            onClick = onReset,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, StOutlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = StOnSurfaceVariant),
            modifier = Modifier.height(52.dp)
        ) {
            Text(
                text = "Reset",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun CompletionBanner(
    message: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.14f)),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_check_circle),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = StOnSurface
                )
            }
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = accentColor)
            }
        }
    }
}

@Composable
private fun FocusSessionStatsCard(
    completedSessions: Int,
    totalFocusMinutes: Int,
    accentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerLow),
        border = BorderStroke(1.dp, StOutlineVariant.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$completedSessions",
                    style = MaterialTheme.typography.headlineMedium,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Sessions Completed",
                    style = MaterialTheme.typography.labelMedium,
                    color = StOnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(StOutlineVariant.copy(alpha = 0.5f))
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${totalFocusMinutes}m",
                    style = MaterialTheme.typography.headlineMedium,
                    color = StOnSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Focused Time",
                    style = MaterialTheme.typography.labelMedium,
                    color = StOnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
