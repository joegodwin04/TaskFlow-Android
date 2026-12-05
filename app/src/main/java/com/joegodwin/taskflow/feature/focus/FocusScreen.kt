package com.joegodwin.taskflow.feature.focus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.ui.components.EditorialGroupHeader
import com.joegodwin.taskflow.core.ui.components.EditorialPillChip
import com.joegodwin.taskflow.core.ui.components.EditorialSegmentedControl
import com.joegodwin.taskflow.core.ui.components.EditorialStatItem
import com.joegodwin.taskflow.core.ui.components.EditorialStatStrip
import com.joegodwin.taskflow.core.ui.components.EditorialTopBar
import com.joegodwin.taskflow.core.ui.components.TaskFlowCard
import com.joegodwin.taskflow.core.ui.components.TaskFlowOutlineButton
import com.joegodwin.taskflow.core.ui.components.TaskFlowPrimaryButton
import com.joegodwin.taskflow.ui.theme.FrauncesFontFamily
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.paperColors

/**
 * Focus / Pomodoro Timer Screen — Paper Editorial Refined layout.
 * Fits within a single Android viewport without unnecessary scrolling, while
 * falling back to vertical scroll only on genuinely short screens or when a completion banner expands.
 */
@Composable
fun FocusScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: FocusViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.syncWithClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val isBreak = uiState.mode != FocusMode.FOCUS
    val accentColor = if (isBreak) {
        MaterialTheme.paperColors.chartSecondary
    } else {
        MaterialTheme.colorScheme.primary
    }
    val trackColor = MaterialTheme.paperColors.line

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progress,
        animationSpec = tween(durationMillis = 300, easing = LinearEasing),
        label = "focus_ring_progress"
    )
    val calmFadeAlpha by animateFloatAsState(
        targetValue = if (uiState.isTimerRunning) 0.45f else 1f,
        animationSpec = tween(durationMillis = 250),
        label = "focus_calm_fade"
    )

    val sessionStepInCycle = (uiState.completedSessions % 4)
    val stateLabel = when {
        uiState.isTimerRunning && isBreak -> "Breathe"
        uiState.isTimerRunning -> "Focusing"
        uiState.hasStarted && uiState.remainingMillis > 0L -> "Paused"
        uiState.remainingMillis == 0L -> "Complete"
        else -> "Ready"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EditorialTopBar(
            title = "Focus",
            onNavigateBack = onNavigateBack
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isCompact = maxHeight < 600.dp
            val needsScroll = maxHeight < 530.dp ||
                (uiState.completionMessage != null && maxHeight < 640.dp)
            val ringSize = when {
                maxHeight < 560.dp -> 172.dp
                maxHeight < 650.dp -> 196.dp
                else -> 212.dp
            }
            val timerFontSize = if (maxHeight < 560.dp) 44.sp else 50.sp

            val bodyModifier = if (needsScroll) {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.xs)
            } else {
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.xs)
            }

            Column(
                modifier = bodyModifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isBreak) {
                        "Step away from the screen for a moment."
                    } else {
                        "One thing at a time."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (isCompact) Spacing.sm else Spacing.smMd)
                )

                // Mode segmented control
                EditorialSegmentedControl(
                    options = listOf(
                        FocusMode.FOCUS to "Focus",
                        FocusMode.SHORT_BREAK to "Short break",
                        FocusMode.LONG_BREAK to "Long break"
                    ),
                    selected = uiState.mode,
                    onSelect = { viewModel.selectMode(it) },
                    fillWidth = true
                )

                Spacer(modifier = Modifier.height(if (isCompact) Spacing.smMd else Spacing.md))

                // Crisp Editorial Timer Ring sized responsively to viewport
                Box(
                    modifier = Modifier.size(ringSize),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 10.dp.toPx()
                        val diameter = size.minDimension - strokePx
                        val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                        val arcSize = Size(diameter, diameter)

                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.formattedTime,
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = timerFontSize,
                            lineHeight = timerFontSize,
                            letterSpacing = (-1).sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFeatureSettings = "tnum"
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stateLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.smMd))

                // 4-session progress bars + caption
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val barColor = when {
                            index < sessionStepInCycle -> MaterialTheme.colorScheme.primary
                            index == sessionStepInCycle && !isBreak ->
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
                            else -> MaterialTheme.paperColors.line
                        }
                        Box(
                            modifier = Modifier
                                .size(width = 24.dp, height = 4.dp)
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isBreak) {
                        "${uiState.completedSessions} completed today"
                    } else {
                        "Session ${sessionStepInCycle + 1} of 4"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Completion banner
                AnimatedVisibility(
                    visible = uiState.completionMessage != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    uiState.completionMessage?.let { message ->
                        TaskFlowCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Spacing.smMd),
                            containerColor = MaterialTheme.paperColors.tint,
                            borderColor = accentColor.copy(alpha = 0.45f),
                            contentPadding = Spacing.smMd
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Icon(
                                    imageVector = ImageVector.vectorResource(R.drawable.ic_check_circle),
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                TaskFlowOutlineButton(
                                    text = "Dismiss",
                                    onClick = { viewModel.dismissCompletionMessage() },
                                    fillWidth = false
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompact) Spacing.smMd else Spacing.md))

                // Primary controls row: Reset + Start/Pause/Resume
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.smMd, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TaskFlowOutlineButton(
                        text = "Reset",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.resetTimer()
                        },
                        enabled = uiState.hasStarted ||
                            uiState.isTimerRunning ||
                            uiState.remainingMillis < uiState.totalDurationMillis,
                        fillWidth = false
                    )

                    val primaryLabel = when {
                        uiState.isTimerRunning -> "Pause"
                        uiState.hasStarted && uiState.remainingMillis > 0L -> "Resume"
                        else -> "Start"
                    }

                    TaskFlowPrimaryButton(
                        text = primaryLabel,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleStartPause()
                        },
                        fillWidth = false,
                        containerColor = accentColor,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.width(148.dp)
                    )
                }

                if (!needsScroll) {
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    Spacer(modifier = Modifier.height(Spacing.md))
                }

                // Calm secondary settings & stats anchored cleanly inside viewport
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(calmFadeAlpha),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialGroupHeader(title = "Duration")
                        if (uiState.isTimerRunning) {
                            Text(
                                text = "Locked while running",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        uiState.mode.presetMinutes.forEach { minutes ->
                            val selected = uiState.selectedDurationMinutes == minutes
                            Box(modifier = Modifier.weight(1f)) {
                                EditorialPillChip(
                                    text = "${minutes}m",
                                    selected = selected,
                                    onClick = {
                                        if (!uiState.isTimerRunning) {
                                            viewModel.selectDuration(minutes)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    EditorialGroupHeader(
                        title = "Today",
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    EditorialStatStrip(
                        items = listOf(
                            EditorialStatItem(
                                value = "${uiState.completedSessions}",
                                label = "Sessions completed"
                            ),
                            EditorialStatItem(
                                value = "${uiState.totalFocusMinutes}m",
                                label = "Focused time"
                            )
                        )
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.smMd))
            }
        }
    }
}
