package com.joegodwin.taskflow.feature.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.ui.components.EditorialGroupHeader
import com.joegodwin.taskflow.core.ui.components.EditorialProgressBar
import com.joegodwin.taskflow.core.ui.components.EditorialStatItem
import com.joegodwin.taskflow.core.ui.components.EditorialStatStrip
import com.joegodwin.taskflow.core.ui.components.EditorialTopBar
import com.joegodwin.taskflow.core.ui.components.ErrorState
import com.joegodwin.taskflow.core.ui.components.LoadingState
import com.joegodwin.taskflow.core.ui.components.TaskFlowCard
import com.joegodwin.taskflow.domain.model.Goal
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.paperColors
import kotlin.math.roundToInt

/**
 * Analytics Screen — Paper Editorial Refined layout.
 * Backed by [AnalyticsViewModel] for real weekly activity, category breakdown, and goals progress.
 */
@Composable
fun AnalyticsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: AnalyticsViewModel = viewModel(
        factory = AnalyticsViewModelFactory(
            taskRepository = RepositoryProvider.getTaskRepository(LocalContext.current),
            goalRepository = RepositoryProvider.getGoalRepository(LocalContext.current)
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EditorialTopBar(
            title = "Analytics",
            onNavigateBack = onNavigateBack
        )

        when {
            uiState.isLoading && !uiState.hasAnyTasks && uiState.goals.isEmpty() -> {
                LoadingState(
                    modifier = Modifier.fillMaxSize(),
                    isFullScreen = true,
                    showSkeleton = true
                )
            }

            uiState.errorMessage != null && !uiState.hasAnyTasks && uiState.goals.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Spacing.screenHorizontal),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorState(
                        message = uiState.errorMessage ?: "Couldn't load analytics.",
                        onRetry = { viewModel.refresh() }
                    )
                }
            }

            else -> {
                val workColor = MaterialTheme.colorScheme.primary
                val personalColor = MaterialTheme.paperColors.chartSecondary
                val learningColor = MaterialTheme.paperColors.chartTertiary
                val otherColor = MaterialTheme.colorScheme.onSurfaceVariant

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = Spacing.screenHorizontal,
                        end = Spacing.screenHorizontal,
                        top = Spacing.xs,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    item(key = "headline_kpi") {
                        // Headline KPI block
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            EditorialGroupHeader(title = "Weekly activity")
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${uiState.completedThisWeek}",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "tasks completed this week",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    }

                    item(key = "stat_strip") {
                        // 3-column stat strip
                        EditorialStatStrip(
                            items = listOf(
                                EditorialStatItem(
                                    value = "${uiState.completionRatePercent}%",
                                    label = "Completion"
                                ),
                                EditorialStatItem(
                                    value = uiState.bestDay?.count?.toString() ?: "0",
                                    label = uiState.bestDay?.let { "Best · ${it.dayLabel}" } ?: "Best day"
                                ),
                                EditorialStatItem(
                                    value = "${uiState.totalCompletedTasks}/${uiState.totalTasks}",
                                    label = "Total done"
                                )
                            )
                        )
                    }

                    item(key = "weekly_chart") {
                        // Category legend & stacked bar chart card
                        TaskFlowCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = Spacing.mdLg
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LegendItem(label = "Work", color = workColor)
                                LegendItem(label = "Personal", color = personalColor)
                                LegendItem(label = "Learning", color = learningColor)
                            }

                            Spacer(modifier = Modifier.height(Spacing.md))

                            WeeklyStackedBarChart(
                                days = uiState.weeklyActivity,
                                bestDay = uiState.bestDay?.dayLabel,
                                workColor = workColor,
                                personalColor = personalColor,
                                learningColor = learningColor,
                                otherColor = otherColor
                            )
                        }
                    }

                    item(key = "by_category") {
                        // Breakdown by category
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EditorialGroupHeader(title = "By category")
                                Text(
                                    text = if (uiState.totalCompletedTasks > 0) {
                                        "${uiState.totalCompletedTasks} completed"
                                    } else {
                                        "No completions"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.paperColors.line, MaterialTheme.shapes.medium)
                            ) {
                                uiState.categoryBreakdown.forEachIndexed { index, item ->
                                    val barColor = when (item.key) {
                                        "work" -> workColor
                                        "personal" -> personalColor
                                        "learning" -> learningColor
                                        else -> otherColor
                                    }
                                    CategoryProgressRow(item = item, color = barColor)
                                    if (index < uiState.categoryBreakdown.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = Spacing.md),
                                            thickness = 1.dp,
                                            color = MaterialTheme.paperColors.line
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "goals_header") {
                        EditorialGroupHeader(title = "Goals progress")
                    }

                    if (uiState.goals.isEmpty()) {
                        item(key = "goals_empty") {
                            TaskFlowCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = Spacing.md
                            ) {
                                Text(
                                    text = "No goals created yet. Add goals in the Goals tab to track progress here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = uiState.goals,
                            key = { _, goal -> goal.id }
                        ) { _, goal ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.paperColors.line, MaterialTheme.shapes.medium)
                            ) {
                                GoalAnalyticsRow(goal = goal)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WeeklyStackedBarChart(
    days: List<DailyCategoryCounts>,
    bestDay: String?,
    workColor: Color,
    personalColor: Color,
    learningColor: Color,
    otherColor: Color
) {
    val maxDayTotal = (days.maxOfOrNull { it.total } ?: 0).coerceAtLeast(1)
    val yAxisTop = if (maxDayTotal <= 4) 4 else maxDayTotal
    val gridColor = MaterialTheme.paperColors.line
    val emptySlotColor = MaterialTheme.paperColors.line
    val mutedText = MaterialTheme.colorScheme.onSurfaceVariant
    val avg = if (days.isNotEmpty()) days.map { it.total }.average().toFloat() else 0f

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier
                    .width(24.dp)
                    .fillMaxHeight()
                    .padding(bottom = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text("$yAxisTop", style = MaterialTheme.typography.labelSmall, color = mutedText, fontSize = 10.sp)
                Text("${yAxisTop / 2}", style = MaterialTheme.typography.labelSmall, color = mutedText, fontSize = 10.sp)
                Text("0", style = MaterialTheme.typography.labelSmall, color = mutedText, fontSize = 10.sp)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                val chartHeight = size.height
                val chartWidth = size.width

                listOf(0f, chartHeight / 2f, chartHeight).forEach { y ->
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(chartWidth, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (avg > 0f) {
                    val avgY = chartHeight - (avg / yAxisTop.toFloat()).coerceIn(0f, 1f) * chartHeight
                    drawLine(
                        color = mutedText.copy(alpha = 0.55f),
                        start = Offset(0f, avgY),
                        end = Offset(chartWidth, avgY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                }

                val slotWidth = chartWidth / days.size.coerceAtLeast(1)
                val barWidth = (slotWidth * 0.48f).coerceAtMost(28.dp.toPx())

                days.forEachIndexed { index, day ->
                    val centerX = slotWidth * index + slotWidth / 2f
                    val leftX = centerX - barWidth / 2f

                    if (day.total == 0) {
                        val pillHeight = 4.dp.toPx()
                        drawRoundRect(
                            color = emptySlotColor,
                            topLeft = Offset(leftX, chartHeight - pillHeight),
                            size = Size(barWidth, pillHeight),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    } else {
                        val segments = buildList {
                            if (day.learning > 0) add(day.learning to learningColor)
                            if (day.personal > 0) add(day.personal to personalColor)
                            if (day.work > 0) add(day.work to workColor)
                            if (day.other > 0) add(day.other to otherColor)
                        }

                        var currentBottom = chartHeight
                        val gapPx = 2.dp.toPx()

                        segments.forEachIndexed { segIdx, (count, color) ->
                            val rawHeight = (count.toFloat() / yAxisTop.toFloat()) * chartHeight
                            val segmentHeight = (rawHeight - if (segIdx > 0) gapPx else 0f).coerceAtLeast(4.dp.toPx())
                            val topY = (currentBottom - segmentHeight).coerceAtLeast(0f)

                            drawRoundRect(
                                color = color,
                                topLeft = Offset(leftX, topY),
                                size = Size(barWidth, currentBottom - topY),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            currentBottom = topY - gapPx
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp)
        ) {
            days.forEach { day ->
                val isBest = bestDay != null && day.label == bestDay
                Text(
                    text = day.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isBest) MaterialTheme.colorScheme.onBackground else mutedText,
                    fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CategoryProgressRow(
    item: CategoryBreakdownItem,
    color: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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
                        .clip(CircleShape)
                        .background(color)
                )
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${item.completedCount}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${item.percentage}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        EditorialProgressBar(
            progress = (item.percentage / 100f).coerceIn(0f, 1f),
            fillColor = color
        )
    }
}

@Composable
private fun GoalAnalyticsRow(goal: Goal) {
    val pct = (goal.progress * 100f).roundToInt().coerceIn(0, 100)
    val accent = if (goal.isCompleted) {
        MaterialTheme.paperColors.chartSecondary
    } else {
        MaterialTheme.colorScheme.primary
    }
    val unitSuffix = if (goal.unit.isNotBlank()) " ${goal.unit}" else ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text(text = goal.icon.ifBlank { "🎯" }, fontSize = 18.sp)
                Column {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${goal.current} / ${goal.target}$unitSuffix",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.titleMedium,
                color = accent
            )
        }

        EditorialProgressBar(
            progress = goal.progress,
            fillColor = accent
        )
    }
}
