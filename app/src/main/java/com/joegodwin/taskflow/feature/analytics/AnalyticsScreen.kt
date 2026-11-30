package com.joegodwin.taskflow.feature.analytics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.ui.components.ErrorState
import com.joegodwin.taskflow.core.ui.components.LoadingState
import com.joegodwin.taskflow.domain.model.Goal
import com.joegodwin.taskflow.ui.theme.ChartAmber
import com.joegodwin.taskflow.ui.theme.ChartPurple
import com.joegodwin.taskflow.ui.theme.ChartTeal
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StSurface)
    ) {
        when {
            uiState.isLoading && !uiState.hasAnyTasks -> {
                LoadingState(modifier = Modifier.align(Alignment.Center))
            }
            uiState.errorMessage != null && !uiState.hasAnyTasks -> {
                ErrorState(
                    message = uiState.errorMessage!!,
                    onRetry = viewModel::refresh,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 72.dp, bottom = Spacing.xl, start = Spacing.md, end = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    // ── 1. Weekly Activity Card + Stacked Chart ───────────────
                    WeeklyActivityCard(uiState = uiState)

                    // ── 2. Category Breakdown ────────────────────────────────
                    CategoryBreakdownCard(
                        breakdown = uiState.categoryBreakdown,
                        totalCompleted = uiState.totalCompletedTasks
                    )

                    // ── 3. Goals Progress ────────────────────────────────────
                    GoalsProgressCard(goals = uiState.goals)
                }
            }
        }

        // ── Fixed top-bar ────────────────────────────────────────────────────
        AnalyticsTopBar(
            onNavigateBack = onNavigateBack,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun AnalyticsTopBar(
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
            text = "Analytics",
            style = MaterialTheme.typography.headlineSmall,
            color = StOnSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun WeeklyActivityCard(uiState: AnalyticsUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerLow),
        border = BorderStroke(1.dp, StOutlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            // Header row: Weekly Activity + summary metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WEEKLY ACTIVITY",
                        style = MaterialTheme.typography.labelMedium,
                        color = StTextMuted,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${uiState.completedThisWeek}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = StOnSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "tasks completed this week",
                            style = MaterialTheme.typography.bodySmall,
                            color = StOnSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
            }

            // Completion Rate & Best Day tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                SummaryStatTile(
                    value = "${uiState.completionRatePercent}%",
                    label = "COMPLETION RATE",
                    subtitle = "${uiState.totalCompletedTasks} of ${uiState.totalTasks} tasks",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatTile(
                    value = uiState.bestDay?.count?.toString() ?: "0",
                    label = if (uiState.bestDay != null) {
                        "BEST DAY (${uiState.bestDay.dayLabel.uppercase()})"
                    } else {
                        "BEST DAY"
                    },
                    subtitle = if (uiState.bestDay != null) "Most active day" else "No completions yet",
                    modifier = Modifier.weight(1f)
                )
            }

            // Category legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(label = "Work", color = ChartPurple)
                LegendItem(label = "Personal", color = ChartTeal)
                LegendItem(label = "Learning", color = ChartAmber)
            }

            // Stacked Bar Chart (Mon - Sun)
            WeeklyStackedBarChart(
                days = uiState.weeklyActivity,
                bestDay = uiState.bestDay?.dayLabel
            )
        }
    }
}

@Composable
private fun SummaryStatTile(
    value: String,
    label: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = StSurfaceContainer,
        border = BorderStroke(1.dp, StOutlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = StOnSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = StOnSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 10.sp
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

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = StOnSurfaceVariant
        )
    }
}

@Composable
private fun WeeklyStackedBarChart(
    days: List<DailyCategoryCounts>,
    bestDay: String?
) {
    val maxDayTotal = (days.maxOfOrNull { it.total } ?: 0).coerceAtLeast(1)
    val yAxisTop = if (maxDayTotal <= 4) 4 else maxDayTotal
    val gridColor = StOutlineVariant.copy(alpha = 0.35f)
    val emptySlotColor = StSurfaceContainerHighest

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Y-axis labels
            Column(
                modifier = Modifier
                    .width(24.dp)
                    .fillMaxHeight()
                    .padding(bottom = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text("$yAxisTop", style = MaterialTheme.typography.labelSmall, color = StTextMuted, fontSize = 10.sp)
                Text("${yAxisTop / 2}", style = MaterialTheme.typography.labelSmall, color = StTextMuted, fontSize = 10.sp)
                Text("0", style = MaterialTheme.typography.labelSmall, color = StTextMuted, fontSize = 10.sp)
            }

            Spacer(Modifier.width(8.dp))

            // Canvas for gridlines + stacked bars
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                val chartHeight = size.height
                val chartWidth = size.width

                // Draw 3 horizontal gridlines (top, middle, bottom)
                listOf(0f, chartHeight / 2f, chartHeight).forEach { y ->
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(chartWidth, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val slotWidth = chartWidth / days.size.coerceAtLeast(1)
                val barWidth = (slotWidth * 0.48f).coerceAtMost(28.dp.toPx())

                days.forEachIndexed { index, day ->
                    val centerX = slotWidth * index + slotWidth / 2f
                    val leftX = centerX - barWidth / 2f

                    if (day.total == 0) {
                        // Subtle baseline pill for empty days
                        val pillHeight = 4.dp.toPx()
                        drawRoundRect(
                            color = emptySlotColor,
                            topLeft = Offset(leftX, chartHeight - pillHeight),
                            size = Size(barWidth, pillHeight),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    } else {
                        val segments = buildList {
                            if (day.learning > 0) add(day.learning to ChartAmber)
                            if (day.personal > 0) add(day.personal to ChartTeal)
                            if (day.work > 0) add(day.work to ChartPurple)
                            if (day.other > 0) add(day.other to StTextMuted)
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

        Spacer(Modifier.height(6.dp))

        // X-axis day labels (Mon..Sun)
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
                    color = if (isBest) StOnSurface else StTextMuted,
                    fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    breakdown: List<CategoryBreakdownItem>,
    totalCompleted: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerLow),
        border = BorderStroke(1.dp, StOutlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BREAKDOWN BY CATEGORY",
                    style = MaterialTheme.typography.labelMedium,
                    color = StTextMuted,
                    letterSpacing = 1.sp
                )
                Text(
                    text = if (totalCompleted > 0) "$totalCompleted completed" else "No completions",
                    style = MaterialTheme.typography.labelSmall,
                    color = StOnSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                breakdown.forEach { item ->
                    val color = when (item.key) {
                        "work" -> ChartPurple
                        "personal" -> ChartTeal
                        "learning" -> ChartAmber
                        else -> StTextMuted
                    }
                    CategoryProgressRow(item = item, color = color)
                }
            }
        }
    }
}

@Composable
private fun CategoryProgressRow(
    item: CategoryBreakdownItem,
    color: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = StSurfaceContainer,
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                        color = StOnSurface,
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
                        color = StOnSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${item.percentage}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = StOnSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(StSurfaceContainerHighest)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = (item.percentage / 100f).coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(color)
                )
            }
        }
    }
}

@Composable
private fun GoalsProgressCard(goals: List<Goal>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerLow),
        border = BorderStroke(1.dp, StOutlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = "GOALS PROGRESS",
                style = MaterialTheme.typography.labelMedium,
                color = StTextMuted,
                letterSpacing = 1.sp
            )

            if (goals.isEmpty()) {
                Text(
                    text = "No goals created yet. Add goals in the Goals tab to track progress here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StOnSurfaceVariant
                )
            } else {
                goals.forEach { goal ->
                    GoalProgressRow(goal = goal)
                }
            }
        }
    }
}

@Composable
private fun GoalProgressRow(goal: Goal) {
    val pct = (goal.progress * 100f).toInt().coerceIn(0, 100)
    val accent = if (goal.isCompleted) StTertiary else StPrimary
    val unitSuffix = if (goal.unit.isNotBlank()) " ${goal.unit}" else ""

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = StSurfaceContainer,
        border = BorderStroke(1.dp, StOutlineVariant.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = goal.icon, fontSize = 18.sp)
                    Column {
                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StOnSurface,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${goal.current} / ${goal.target}$unitSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            color = StOnSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(StSurfaceContainerHighest)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = goal.progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent)
                )
            }
        }
    }
}
