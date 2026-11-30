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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.ui.components.ErrorState
import com.joegodwin.taskflow.core.ui.components.LoadingState
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.ui.theme.PriorityHigh
import com.joegodwin.taskflow.ui.theme.PriorityLow
import com.joegodwin.taskflow.ui.theme.PriorityMedium
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.StOnSurface
import com.joegodwin.taskflow.ui.theme.StOnSurfaceVariant
import com.joegodwin.taskflow.ui.theme.StPrimary
import com.joegodwin.taskflow.ui.theme.StSurface
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHigh
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHighest
import com.joegodwin.taskflow.ui.theme.StTertiary
import com.joegodwin.taskflow.ui.theme.StTextMuted
import com.joegodwin.taskflow.ui.theme.StatusSuccess
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Reports Screen — Stitch Reports Dashboard.
 *
 * Layout (top → bottom):
 *   1. Fixed top-bar     — "Reports" title
 *   2. Key metrics row   — completion rate, completed tasks, pending tasks, streak
 *   3. Task distribution — completed vs pending with progress bar
 *   4. Priority breakdown — high/medium/low with colored bars
 *   5. Productivity trend — 7-day completion trend (bar chart)
 *   6. Best day highlight — day with most completions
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

    Box(modifier = Modifier.fillMaxSize().background(StSurface)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 64.dp, bottom = Spacing.xl)
        ) {
            // ── 1. Key metrics row ────────────────────────────────────────────
            KeyMetricsRow(
                reportData = uiState.reportData,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )

            Spacer(Modifier.height(Spacing.lg))

            // ── 2. Task distribution ─────────────────────────────────────────
            TaskDistributionCard(
                reportData = uiState.reportData,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )

            Spacer(Modifier.height(Spacing.lg))

            // ── 3. Priority breakdown ─────────────────────────────────────────
            PriorityBreakdownCard(
                reportData = uiState.reportData,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )

            Spacer(Modifier.height(Spacing.lg))

            // ── 4. Productivity trend ─────────────────────────────────────────
            ProductivityTrendCard(
                weekAgoTasks = uiState.weekAgoTasks,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )

            Spacer(Modifier.height(Spacing.lg))

            // ── 5. Best day highlight ────────────────────────────────────────
            BestDayCard(
                bestDay = uiState.reportData.bestDay,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )

            Spacer(Modifier.height(Spacing.xl))
        }

        // ── Fixed top-bar (above scrolling content) ────────────────────────────
        ReportsTopBar(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        )

        // ── Loading / Error overlays ─────────────────────────────────────────
        if (uiState.isLoading) {
            LoadingState(modifier = Modifier.align(Alignment.Center))
        }

        if (uiState.errorMessage != null && uiState.tasks.isEmpty()) {
            ErrorState(
                message = uiState.errorMessage!!,
                onRetry = viewModel::refresh,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun ReportsTopBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(StSurfaceContainerHigh.copy(alpha = 0.92f))
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = Spacing.md),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Reports",
            style = MaterialTheme.typography.headlineSmall,
            color = StOnSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun KeyMetricsRow(
    reportData: ReportData,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        // Completion Rate Card
        MetricCard(
            title = "Rate",
            value = "${reportData.completionRate.toInt()}%",
            subtitle = "of ${reportData.totalTasks} total",
            icon = R.drawable.ic_nav_tasks_filled,
            iconTint = StPrimary,
            backgroundColor = StSurfaceContainerHigh,
            modifier = Modifier.weight(1f)
        )

        // Completed Tasks Card
        MetricCard(
            title = "Done",
            value = reportData.completedTasks.toString(),
            subtitle = "completed",
            icon = R.drawable.ic_nav_tasks_filled,
            iconTint = StatusSuccess,
            backgroundColor = StSurfaceContainerHigh,
            modifier = Modifier.weight(1f)
        )

        // Pending Tasks Card
        MetricCard(
            title = "Pending",
            value = reportData.pendingTasks.toString(),
            subtitle = "remaining",
            icon = R.drawable.ic_nav_tasks_outline,
            iconTint = StTextMuted,
            backgroundColor = StSurfaceContainerHigh,
            modifier = Modifier.weight(1f)
        )

        // Streak Card
        MetricCard(
            title = "Streak",
            value = "${reportData.streakDays}d",
            subtitle = "in a row",
            icon = R.drawable.ic_nav_focus_filled,
            iconTint = StTertiary,
            backgroundColor = StSurfaceContainerHigh,
            modifier = Modifier.weight(1f)
        )
    }
}

// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: Int,
    iconTint: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(116.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.sm),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = StOnSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = ImageVector.vectorResource(icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = StOnSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = StTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 10.sp
                )
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun TaskDistributionCard(
    reportData: ReportData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            Text(
                text = "Task Distribution",
                style = MaterialTheme.typography.titleMedium,
                color = StOnSurface,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = Spacing.sm)
            )

            // Completed vs Pending bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Completed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StatusSuccess,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${reportData.completedTasks}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StOnSurface
                    )
                }

                Spacer(Modifier.height(Spacing.xs))

                // Progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(StSurfaceContainerHighest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = (reportData.completionRate / 100f).coerceIn(0f, 1f))
                            .fillMaxSize()
                            .background(StatusSuccess)
                    )
                }

                Spacer(Modifier.height(Spacing.xs))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pending",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StTextMuted,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${reportData.pendingTasks}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StOnSurface
                    )
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun PriorityBreakdownCard(
    reportData: ReportData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            Text(
                text = "Priority Breakdown",
                style = MaterialTheme.typography.titleMedium,
                color = StOnSurface,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = Spacing.sm)
            )

            // Priority bars
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                PriorityBar(
                    priority = "High",
                    count = reportData.highPriorityCount,
                    color = PriorityHigh,
                    total = reportData.totalTasks
                )

                PriorityBar(
                    priority = "Medium",
                    count = reportData.mediumPriorityCount,
                    color = PriorityMedium,
                    total = reportData.totalTasks
                )

                PriorityBar(
                    priority = "Low",
                    count = reportData.lowPriorityCount,
                    color = PriorityLow,
                    total = reportData.totalTasks
                )
            }
        }
    }
}

@Composable
private fun PriorityBar(
    priority: String,
    count: Int,
    color: Color,
    total: Int
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(color, RoundedCornerShape(2.dp))
                )
                Text(
                    text = priority,
                    style = MaterialTheme.typography.bodySmall,
                    color = StOnSurface
                )
            }

            Text(
                text = "$count",
                style = MaterialTheme.typography.bodySmall,
                color = StOnSurfaceVariant
            )
        }

        Spacer(Modifier.height(Spacing.xs))

        // Bar background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(StSurfaceContainerHighest)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (if (total > 0) count.toFloat() / total else 0f).coerceIn(0f, 1f))
                    .fillMaxSize()
                    .background(color)
            )
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun ProductivityTrendCard(
    weekAgoTasks: List<Task>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            Text(
                text = "Productivity Trend (Last 7 Days)",
                style = MaterialTheme.typography.titleMedium,
                color = StOnSurface,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = Spacing.sm)
            )

            Text(
                text = "Completed: ${weekAgoTasks.count { it.isCompleted }} tasks",
                style = MaterialTheme.typography.bodySmall,
                color = StOnSurfaceVariant,
                modifier = Modifier.padding(bottom = Spacing.md)
            )

            // Bar chart for last 7 days
            WeekDayBarChart(
                tasks = weekAgoTasks,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            )
        }
    }
}

@Composable
private fun WeekDayBarChart(
    tasks: List<Task>,
    modifier: Modifier = Modifier
) {
    val dayCounts = calculateDayCounts(tasks)
    val maxCount = dayCounts.maxOrNull() ?: 0

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        for (i in 0..6) {
            val dayName = getDayName(i)
            val count = dayCounts[i]
            val barHeight = if (maxCount > 0) (count * 40 / maxCount).dp else 0.dp

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (count > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barHeight)
                            .background(
                                StPrimary,
                                RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                            )
                    )
                }
                Text(
                    text = dayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = StOnSurfaceVariant
                )
            }
        }
    }
}

private fun calculateDayCounts(tasks: List<Task>): IntArray {
    val dayCounts = IntArray(7) // 0 = Sunday, 6 = Saturday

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

private fun getDayName(dayIndex: Int): String {
    val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    return days[dayIndex]
}

// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun BestDayCard(
    bestDay: DayReport?,
    modifier: Modifier = Modifier
) {
    if (bestDay == null) return

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_nav_focus_filled),
                    contentDescription = null,
                    tint = StTertiary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Best Day",
                    style = MaterialTheme.typography.titleMedium,
                    color = StOnSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(Spacing.sm))

            Text(
                text = formatDate(bestDay.date),
                style = MaterialTheme.typography.headlineSmall,
                color = StOnSurface,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${bestDay.completedCount} tasks completed",
                style = MaterialTheme.typography.bodyMedium,
                color = StOnSurfaceVariant
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
