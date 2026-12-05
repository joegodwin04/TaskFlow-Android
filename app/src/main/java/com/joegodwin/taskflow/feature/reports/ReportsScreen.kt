package com.joegodwin.taskflow.feature.reports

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.ui.components.EditorialGroupHeader
import com.joegodwin.taskflow.core.ui.components.EditorialProgressBar
import com.joegodwin.taskflow.core.ui.components.EditorialStatItem
import com.joegodwin.taskflow.core.ui.components.EditorialStatStrip
import com.joegodwin.taskflow.core.ui.components.ErrorState
import com.joegodwin.taskflow.core.ui.components.LoadingState
import com.joegodwin.taskflow.core.ui.components.TaskFlowCard
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.ui.theme.FrauncesFontFamily
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.paperColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Reports Screen — Paper Editorial Refined layout.
 * Preserves [ReportsViewModel] calculations for completion rate, priority breakdown,
 * 7-day trend, and best day.
 */
@Composable
fun ReportsScreen(
    navController: NavController? = null,
    viewModel: ReportsViewModel = viewModel(
        factory = ReportsViewModelFactory(
            RepositoryProvider.getTaskRepository(LocalContext.current)
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val report = uiState.reportData

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.smMd)
        ) {
            Text(
                text = "Reports",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "A calm summary of your progress.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.paperColors.line)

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
                        message = uiState.errorMessage ?: "Couldn't load report.",
                        onRetry = viewModel::refresh
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.mdLg)
                ) {
                    // Editorial Stat Strip (.stat3)
                    EditorialStatStrip(
                        items = listOf(
                            EditorialStatItem("${report.completionRate.toInt()}%", "Rate"),
                            EditorialStatItem("${report.completedTasks}", "Done"),
                            EditorialStatItem("${report.pendingTasks}", "Pending"),
                            EditorialStatItem("${report.streakDays}d", "Streak")
                        )
                    )

                    // Editorial Paper Summary Preview (.paper)
                    TaskFlowCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = Spacing.mdLg
                    ) {
                        Text(
                            text = "TASK DISTRIBUTION",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${report.completedTasks} of ${report.totalTasks} tasks completed",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FrauncesFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(Spacing.md))
                        EditorialProgressBar(
                            progress = (report.completionRate / 100f).coerceIn(0f, 1f),
                            fillColor = MaterialTheme.paperColors.chartSecondary
                        )
                        Spacer(modifier = Modifier.height(Spacing.sm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Completed: ${report.completedTasks}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.paperColors.chartSecondary
                            )
                            Text(
                                text = "Remaining: ${report.pendingTasks}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Priority breakdown
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        EditorialGroupHeader(title = "Priority breakdown")
                        TaskFlowCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = Spacing.mdLg
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                                PriorityBreakdownBar(
                                    label = "High",
                                    count = report.highPriorityCount,
                                    total = report.totalTasks,
                                    color = MaterialTheme.colorScheme.error
                                )
                                PriorityBreakdownBar(
                                    label = "Medium",
                                    count = report.mediumPriorityCount,
                                    total = report.totalTasks,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                PriorityBreakdownBar(
                                    label = "Low",
                                    count = report.lowPriorityCount,
                                    total = report.totalTasks,
                                    color = MaterialTheme.paperColors.chartSecondary
                                )
                            }
                        }
                    }

                    // 7-day trend
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        EditorialGroupHeader(title = "Last 7 days")
                        TaskFlowCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = Spacing.mdLg
                        ) {
                            Text(
                                text = "Completed: ${uiState.weekAgoTasks.count { it.isCompleted }} tasks",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(Spacing.md))
                            WeekDayBarChart(
                                tasks = uiState.weekAgoTasks,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                            )
                        }
                    }

                    // Best day highlight
                    report.bestDay?.let { best ->
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            EditorialGroupHeader(title = "Highlight")
                            TaskFlowCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = MaterialTheme.paperColors.tint,
                                contentPadding = Spacing.mdLg
                            ) {
                                Text(
                                    text = "Best Day",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatReportDate(best.date),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${best.completedCount} tasks completed",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun PriorityBreakdownBar(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(color)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "$count",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        EditorialProgressBar(
            progress = if (total > 0) count.toFloat() / total.toFloat() else 0f,
            fillColor = color
        )
    }
}

@Composable
private fun WeekDayBarChart(
    tasks: List<Task>,
    modifier: Modifier = Modifier
) {
    val dayCounts = calculateDayCounts(tasks)
    val maxCount = dayCounts.maxOrNull() ?: 0
    val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.Bottom
    ) {
        for (i in 0..6) {
            val count = dayCounts[i]
            val barHeight = if (maxCount > 0 && count > 0) (count * 44 / maxCount).coerceAtLeast(4).dp else 3.dp

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(barHeight)
                        .background(
                            color = if (count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.paperColors.line,
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                        )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = days[i],
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun calculateDayCounts(tasks: List<Task>): IntArray {
    val dayCounts = IntArray(7)
    for (task in tasks) {
        if (task.isCompleted) {
            val taskTime = when {
                task.dueDate != null && task.dueDate > 0L -> task.dueDate
                task.createdAt > 0L -> task.createdAt
                else -> System.currentTimeMillis()
            }
            val cal = Calendar.getInstance().apply { timeInMillis = taskTime }
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
            if (dayOfWeek in 0..6) {
                dayCounts[dayOfWeek]++
            }
        }
    }
    return dayCounts
}

private fun formatReportDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
