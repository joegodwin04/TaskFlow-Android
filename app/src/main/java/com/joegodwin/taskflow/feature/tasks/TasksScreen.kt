package com.joegodwin.taskflow.feature.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.ui.components.EditorialCheckbox
import com.joegodwin.taskflow.core.ui.components.EditorialGroupHeader
import com.joegodwin.taskflow.core.ui.components.EditorialPillChip
import com.joegodwin.taskflow.core.ui.components.EditorialPriorityPill
import com.joegodwin.taskflow.core.ui.components.EditorialProgressBar
import com.joegodwin.taskflow.core.ui.components.ErrorState
import com.joegodwin.taskflow.core.ui.components.LoadingState
import com.joegodwin.taskflow.core.ui.components.TaskFlowCard
import com.joegodwin.taskflow.core.ui.components.TaskFlowOutlineButton
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.paperColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val taskDueDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())

/**
 * Tasks Screen — Paper Editorial Refined layout.
 * Uses true [LazyColumn] item virtualization so large task lists compose and draw
 * only visible rows on the main thread.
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

    val totalCount = uiState.tasks.size
    val pendingTasks = remember(uiState.tasks) { uiState.tasks.filter { !it.isCompleted } }
    val completedTasks = remember(uiState.tasks) { uiState.tasks.filter { it.isCompleted } }

    val filteredTasks = remember(uiState.tasks, uiState.filter, pendingTasks, completedTasks) {
        when (uiState.filter) {
            TaskFilter.ALL -> uiState.tasks
            TaskFilter.PENDING -> pendingTasks
            TaskFilter.COMPLETED -> completedTasks
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Editorial header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = Spacing.screenHorizontal,
                    end = Spacing.smMd,
                    top = Spacing.smMd,
                    bottom = Spacing.xs
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tasks",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (totalCount == 0) {
                        "No tasks captured yet"
                    } else {
                        "${pendingTasks.size} open · ${completedTasks.size} done"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = { viewModel.refresh() },
                modifier = Modifier.size(Spacing.minTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh tasks",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Subtle completion bar when tasks exist
        if (totalCount > 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screenHorizontal)
                    .padding(bottom = Spacing.smMd)
            ) {
                EditorialProgressBar(
                    progress = completedTasks.size.toFloat() / totalCount.toFloat()
                )
            }
        }

        // Filter pill row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal)
                .padding(bottom = Spacing.smMd),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            EditorialPillChip(
                text = "All",
                count = totalCount,
                selected = uiState.filter == TaskFilter.ALL,
                onClick = { viewModel.setFilter(TaskFilter.ALL) },
                useAccentWhenSelected = true
            )
            EditorialPillChip(
                text = "Pending",
                count = pendingTasks.size,
                selected = uiState.filter == TaskFilter.PENDING,
                onClick = { viewModel.setFilter(TaskFilter.PENDING) },
                useAccentWhenSelected = true
            )
            EditorialPillChip(
                text = "Completed",
                count = completedTasks.size,
                selected = uiState.filter == TaskFilter.COMPLETED,
                onClick = { viewModel.setFilter(TaskFilter.COMPLETED) },
                useAccentWhenSelected = true
            )
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.paperColors.line
        )

        when {
            uiState.isLoading && uiState.tasks.isEmpty() -> {
                LoadingState(
                    modifier = Modifier.fillMaxSize(),
                    isFullScreen = true,
                    showSkeleton = true
                )
            }

            uiState.errorMessage != null && uiState.tasks.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Spacing.screenHorizontal),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorState(
                        message = uiState.errorMessage ?: "Couldn't load tasks.",
                        onRetry = { viewModel.refresh() }
                    )
                }
            }

            else -> {
                val borderColor = MaterialTheme.paperColors.line
                val surfaceColor = MaterialTheme.colorScheme.surface

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = Spacing.screenHorizontal,
                        end = Spacing.screenHorizontal,
                        top = Spacing.md,
                        bottom = 84.dp
                    )
                ) {
                    if (uiState.errorMessage != null) {
                        item(key = "sync_error_banner") {
                            SyncErrorBanner(
                                message = uiState.errorMessage!!,
                                onRetry = { viewModel.refresh() }
                            )
                            Spacer(modifier = Modifier.height(Spacing.md))
                        }
                    }

                    if (filteredTasks.isEmpty()) {
                        item(key = "empty_state") {
                            TasksEmptyEditorialCard(filter = uiState.filter)
                        }
                    } else if (uiState.filter == TaskFilter.ALL && pendingTasks.isNotEmpty() && completedTasks.isNotEmpty()) {
                        item(key = "open_header") {
                            EditorialGroupHeader(
                                title = "Open (${pendingTasks.size})",
                                modifier = Modifier.padding(bottom = Spacing.sm)
                            )
                        }
                        taskEditorialGroupSection(
                            keyPrefix = "open_",
                            tasks = pendingTasks,
                            surfaceColor = surfaceColor,
                            borderColor = borderColor,
                            onToggle = { viewModel.toggleTaskCompletion(it) },
                            onDelete = { viewModel.deleteTask(it.id) }
                        )
                        item(key = "done_header") {
                            EditorialGroupHeader(
                                title = "Completed (${completedTasks.size})",
                                modifier = Modifier.padding(top = Spacing.lg, bottom = Spacing.sm)
                            )
                        }
                        taskEditorialGroupSection(
                            keyPrefix = "done_",
                            tasks = completedTasks,
                            surfaceColor = surfaceColor,
                            borderColor = borderColor,
                            onToggle = { viewModel.toggleTaskCompletion(it) },
                            onDelete = { viewModel.deleteTask(it.id) }
                        )
                    } else {
                        taskEditorialGroupSection(
                            keyPrefix = "filtered_",
                            tasks = filteredTasks,
                            surfaceColor = surfaceColor,
                            borderColor = borderColor,
                            onToggle = { viewModel.toggleTaskCompletion(it) },
                            onDelete = { viewModel.deleteTask(it.id) }
                        )
                    }
                }
            }
        }
    }
}

private fun LazyListScope.taskEditorialGroupSection(
    keyPrefix: String,
    tasks: List<Task>,
    surfaceColor: Color,
    borderColor: Color,
    onToggle: (Task) -> Unit,
    onDelete: (Task) -> Unit
) {
    itemsIndexed(
        items = tasks,
        key = { _, task -> "$keyPrefix${task.id}" },
        contentType = { _, _ -> "task_row" }
    ) { index, task ->
        val isFirst = index == 0
        val isLast = index == tasks.lastIndex
        val shape = RoundedCornerShape(
            topStart = if (isFirst) 14.dp else 0.dp,
            topEnd = if (isFirst) 14.dp else 0.dp,
            bottomStart = if (isLast) 14.dp else 0.dp,
            bottomEnd = if (isLast) 14.dp else 0.dp
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(surfaceColor)
                .drawBehind {
                    val stroke = 1.dp.toPx()
                    val half = stroke / 2f
                    val r = 14.dp.toPx()
                    val w = size.width
                    val h = size.height

                    when {
                        isFirst && isLast -> {
                            drawRoundRect(
                                color = borderColor,
                                topLeft = Offset(half, half),
                                size = androidx.compose.ui.geometry.Size(w - stroke, h - stroke),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
                                style = Stroke(width = stroke)
                            )
                        }
                        isFirst -> {
                            val topPath = Path().apply {
                                moveTo(half, h)
                                lineTo(half, r)
                                arcTo(
                                    rect = Rect(half, half, half + 2 * r, half + 2 * r),
                                    startAngleDegrees = 180f,
                                    sweepAngleDegrees = 90f,
                                    forceMoveTo = false
                                )
                                lineTo(w - half - r, half)
                                arcTo(
                                    rect = Rect(w - half - 2 * r, half, w - half, half + 2 * r),
                                    startAngleDegrees = 270f,
                                    sweepAngleDegrees = 90f,
                                    forceMoveTo = false
                                )
                                lineTo(w - half, h)
                            }
                            drawPath(path = topPath, color = borderColor, style = Stroke(width = stroke))
                        }
                        isLast -> {
                            val bottomPath = Path().apply {
                                moveTo(half, 0f)
                                lineTo(half, h - half - r)
                                arcTo(
                                    rect = Rect(half, h - half - 2 * r, half + 2 * r, h - half),
                                    startAngleDegrees = 180f,
                                    sweepAngleDegrees = -90f,
                                    forceMoveTo = false
                                )
                                lineTo(w - half - r, h - half)
                                arcTo(
                                    rect = Rect(w - half - 2 * r, h - half - 2 * r, w - half, h - half),
                                    startAngleDegrees = 90f,
                                    sweepAngleDegrees = -90f,
                                    forceMoveTo = false
                                )
                                lineTo(w - half, 0f)
                            }
                            drawPath(path = bottomPath, color = borderColor, style = Stroke(width = stroke))
                        }
                        else -> {
                            drawLine(
                                color = borderColor,
                                start = Offset(half, 0f),
                                end = Offset(half, h),
                                strokeWidth = stroke
                            )
                            drawLine(
                                color = borderColor,
                                start = Offset(w - half, 0f),
                                end = Offset(w - half, h),
                                strokeWidth = stroke
                            )
                        }
                    }
                }
        ) {
            TaskEditorialRow(
                task = task,
                onToggle = { onToggle(task) },
                onDelete = { onDelete(task) }
            )
            if (!isLast) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = Spacing.md),
                    thickness = 1.dp,
                    color = borderColor
                )
            }
        }
    }
}

@Composable
private fun TaskEditorialRow(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = Spacing.xs,
                end = Spacing.xs,
                top = Spacing.smMd,
                bottom = Spacing.smMd
            ),
        verticalAlignment = Alignment.Top
    ) {
        EditorialCheckbox(
            checked = task.isCompleted,
            onCheckedChange = onToggle
        )

        Spacer(modifier = Modifier.width(Spacing.xs))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (task.isCompleted) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (!task.description.isNullOrBlank()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                EditorialPriorityPill(priority = task.priority)

                if (task.category.isNotBlank() && task.category != "other") {
                    Text(
                        text = task.category.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                task.dueDate?.let { epoch ->
                    val dateLabel = remember(epoch) { formatTaskDueDate(epoch) }
                    if (dateLabel.isNotEmpty()) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(Spacing.minTouchTarget)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete ${task.title}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun TasksEmptyEditorialCard(filter: TaskFilter) {
    val (heading, subtitle) = when (filter) {
        TaskFilter.ALL -> "A clear page" to "Tap + to add a task for today."
        TaskFilter.PENDING -> "Nothing left open" to "Everything on your list is checked off."
        TaskFilter.COMPLETED -> "No completed tasks yet" to "Finished tasks will collect here."
    }

    TaskFlowCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = Spacing.lg
    ) {
        Text(
            text = heading,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(Spacing.xs))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SyncErrorBanner(
    message: String,
    onRetry: () -> Unit
) {
    TaskFlowCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MaterialTheme.colorScheme.error,
        contentPadding = Spacing.md
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sync warning",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(Spacing.sm))
            TaskFlowOutlineButton(
                text = "Retry",
                onClick = onRetry,
                fillWidth = false
            )
        }
    }
}

private fun formatTaskDueDate(epochMillis: Long): String {
    return try {
        Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .format(taskDueDateFormatter)
    } catch (_: Exception) {
        ""
    }
}
