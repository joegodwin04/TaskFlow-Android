package com.joegodwin.taskflow.feature.tasks

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.domain.model.TaskPriority
import com.joegodwin.taskflow.ui.theme.BorderSubtle
import com.joegodwin.taskflow.ui.theme.PriorityHigh
import com.joegodwin.taskflow.ui.theme.PriorityLow
import com.joegodwin.taskflow.ui.theme.PriorityMedium
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.StError
import com.joegodwin.taskflow.ui.theme.StErrorContainer
import com.joegodwin.taskflow.ui.theme.StOnSurface
import com.joegodwin.taskflow.ui.theme.StOnSurfaceVariant
import com.joegodwin.taskflow.ui.theme.StPrimary
import com.joegodwin.taskflow.ui.theme.StPrimaryContainer
import com.joegodwin.taskflow.ui.theme.StSurface
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHigh
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHighest
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerLow
import com.joegodwin.taskflow.ui.theme.StTextMuted
import com.joegodwin.taskflow.ui.theme.StatusError

/**
 * Tasks Screen — Stitch Tasks Dashboard.
 * Backed by the real backend via [TasksViewModel] and shared [TaskRepository].
 */
@Composable
fun TasksScreen(
    navController: NavController,
    viewModel: TasksViewModel = viewModel(
        factory = TasksViewModelFactory(
            RepositoryProvider.getTaskRepository(LocalContext.current)
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    val filteredTasks = when (uiState.filter) {
        TaskFilter.ALL -> uiState.tasks
        TaskFilter.PENDING -> uiState.tasks.filter { !it.isCompleted }
        TaskFilter.COMPLETED -> uiState.tasks.filter { it.isCompleted }
    }

    val pendingCount = uiState.tasks.count { !it.isCompleted }
    val completedCount = uiState.tasks.count { it.isCompleted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StSurface)
            .statusBarsPadding()
    ) {
        // ── Top Header ──────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Tasks",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = StOnSurface
                )
                Text(
                    text = "$pendingCount pending • $completedCount completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = StOnSurfaceVariant
                )
            }

            IconButton(
                onClick = viewModel::refresh,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(StSurfaceContainerHigh)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_nav_tasks_outline),
                    contentDescription = "Refresh",
                    tint = StPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.height(Spacing.xs))

        // ── Filter Chips ────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            FilterChip(
                label = "All (${uiState.tasks.size})",
                isSelected = uiState.filter == TaskFilter.ALL,
                onClick = { viewModel.setFilter(TaskFilter.ALL) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                label = "Pending ($pendingCount)",
                isSelected = uiState.filter == TaskFilter.PENDING,
                onClick = { viewModel.setFilter(TaskFilter.PENDING) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                label = "Completed ($completedCount)",
                isSelected = uiState.filter == TaskFilter.COMPLETED,
                onClick = { viewModel.setFilter(TaskFilter.COMPLETED) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(Spacing.sm))

        // ── Task List / States ───────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when {
                uiState.isLoading && uiState.tasks.isEmpty() -> {
                    // Full screen loading
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = StPrimary,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(Spacing.md))
                        Text(
                            text = "Loading your tasks…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StTextMuted
                        )
                    }
                }

                uiState.errorMessage != null && uiState.tasks.isEmpty() -> {
                    // Error state
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(Spacing.xl),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = uiState.errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusError
                        )
                        Spacer(Modifier.height(Spacing.md))
                        TextButton(onClick = viewModel::refresh) {
                            Text(text = "Try Again", color = StPrimary)
                        }
                    }
                }

                filteredTasks.isEmpty() -> {
                    // Empty state
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(Spacing.xl),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(StSurfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.ic_nav_tasks_outline),
                                contentDescription = null,
                                tint = StPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(Modifier.height(Spacing.md))
                        Text(
                            text = when (uiState.filter) {
                                TaskFilter.ALL -> "No tasks yet"
                                TaskFilter.PENDING -> "No pending tasks"
                                TaskFilter.COMPLETED -> "No completed tasks yet"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = StOnSurface
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            text = "Tap the + button below to create a new task.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StTextMuted
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = Spacing.md,
                            end = Spacing.md,
                            top = Spacing.sm,
                            bottom = 88.dp // Space for bottom bar and FAB
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        items(filteredTasks, key = { it.id }) { task ->
                            TaskCardItem(
                                task = task,
                                onToggle = { viewModel.toggleTaskCompletion(task) },
                                onDelete = { viewModel.deleteTask(task.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// TaskCardItem — Stitch card component for a single task row
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun TaskCardItem(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val highPriorityBg = StErrorContainer.copy(alpha = 0.4f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (task.isCompleted) StSurfaceContainerLow.copy(alpha = 0.6f) else StSurfaceContainerLow)
            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
            .padding(Spacing.smMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.smMd)
    ) {
        // Checkbox
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (task.isCompleted) StPrimaryContainer else StSurfaceContainerHighest)
                .border(
                    width = 1.dp,
                    color = if (task.isCompleted) StPrimary else BorderSubtle,
                    shape = RoundedCornerShape(6.dp)
                )
                .clickable { onToggle() },
            contentAlignment = Alignment.Center
        ) {
            if (task.isCompleted) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_nav_home_filled),
                    contentDescription = "Completed",
                    tint = StOnSurface,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Details
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = if (task.isCompleted) StOnSurfaceVariant else StOnSurface,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (!task.description.isNullOrBlank()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = StTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val priorityLabel = when (task.priority) {
                    TaskPriority.HIGH -> "High"
                    TaskPriority.MEDIUM -> "Medium"
                    TaskPriority.LOW -> "Low"
                }
                when (task.priority) {
                    TaskPriority.HIGH -> {
                        TaskChip(label = priorityLabel, bgColor = highPriorityBg, textColor = StError)
                    }
                    TaskPriority.MEDIUM -> {
                        TaskChip(label = priorityLabel, bgColor = StSurfaceContainerHigh, textColor = StOnSurfaceVariant)
                    }
                    TaskPriority.LOW -> {
                        TaskChip(label = priorityLabel, bgColor = StSurfaceContainerHighest, textColor = StTextMuted)
                    }
                }
            }
        }

        // Delete button
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_nav_focus_outline),
                contentDescription = "Delete task",
                tint = StTextMuted.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// FilterChip — animated filter pill
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun FilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) StPrimary else StSurfaceContainerHigh,
        animationSpec = tween(durationMillis = 180),
        label = "filterChipBg_$label"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else StOnSurfaceVariant,
        animationSpec = tween(durationMillis = 180),
        label = "filterChipText_$label"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.sm)
    ) {
        Text(
            text = label,
            color = textColor,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 12.5.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun TaskChip(label: String, bgColor: Color, textColor: Color) {
    Surface(shape = RoundedCornerShape(999.dp), color = bgColor) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
