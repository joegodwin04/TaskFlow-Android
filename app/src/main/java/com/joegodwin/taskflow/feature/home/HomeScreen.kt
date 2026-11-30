package com.joegodwin.taskflow.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.StError
import com.joegodwin.taskflow.ui.theme.StErrorContainer
import com.joegodwin.taskflow.ui.theme.StOnSurface
import com.joegodwin.taskflow.ui.theme.StOnSurfaceVariant
import com.joegodwin.taskflow.ui.theme.StOnTertiary
import com.joegodwin.taskflow.ui.theme.StOutline
import com.joegodwin.taskflow.ui.theme.StOutlineVariant
import com.joegodwin.taskflow.ui.theme.StPrimary
import com.joegodwin.taskflow.ui.theme.StPrimaryContainer
import com.joegodwin.taskflow.ui.theme.StSecondary
import com.joegodwin.taskflow.ui.theme.StSecondaryContainer
import com.joegodwin.taskflow.ui.theme.StSurface
import com.joegodwin.taskflow.ui.theme.StSurfaceContainer
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHigh
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHighest
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerLow
import com.joegodwin.taskflow.ui.theme.StTertiary
import com.joegodwin.taskflow.ui.theme.StTertiaryContainer
import com.joegodwin.taskflow.ui.theme.StTextMuted
import com.joegodwin.taskflow.ui.theme.StatusError
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.IsoFields
import java.util.Locale

// ─────────────────────────────────────────────────────────────────────────────
// HomeScreen — Stitch Home Dashboard (screen taskflow_home_dashboard)
//
// Layout (top → bottom):
//   1. Fixed top-bar     — TaskFlow logo, notification bell, avatar
//   2. Greeting section  — sync status, week badge, user name + date, calendar icon
//   3. Metrics grid      — 3-column: Tasks / Focus / Habits with mini progress bars
//   4. Deep Work banner  — Focus Mode card with 25-min session and Start button
//   5. Today's Tasks     — list rows with checkboxes, chips, time; "View All" link
//   6. Daily Habits      — 2×2 grid with streak indicators and completion toggles
//   7. Quarterly Goals   — vertical list with progress bars and metadata
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun HomeScreen(
    navController: NavController,
    isFocusTimerRunning: Boolean = false,
    focusTimerDisplay: String? = null,
    onStartFocusSession: () -> Unit = {},
    onNavigateToTasks: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(
            taskRepository = RepositoryProvider.getTaskRepository(LocalContext.current),
            goalRepository = RepositoryProvider.getGoalRepository(LocalContext.current),
            authRepository = RepositoryProvider.getAuthRepository(LocalContext.current)
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                // Top content starts below the fixed header (64 dp)
                .padding(top = 64.dp, bottom = Spacing.xl)
        ) {
            // ── 2. Greeting section ──────────────────────────────────────────
            GreetingSection(
                userName = uiState.userName,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )

            Spacer(Modifier.height(Spacing.md))

            // ── 3. Metrics grid ──────────────────────────────────────────────
            MetricsGrid(
                tasks = uiState.tasks,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )

            Spacer(Modifier.height(Spacing.md))

            // ── 4. Deep Work focus banner ────────────────────────────────────
            DeepWorkBanner(
                tasks = uiState.tasks,
                isFocusTimerRunning = isFocusTimerRunning,
                focusTimerDisplay = focusTimerDisplay,
                onStartSession = onStartFocusSession,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )

            Spacer(Modifier.height(Spacing.lg))

            // ── 5. Today's Tasks ─────────────────────────────────────────────
            TodaysTasksSection(
                tasks = uiState.tasks,
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                onToggleTask = viewModel::toggleTaskCompletion,
                onRetry = viewModel::refresh,
                onViewAll = onNavigateToTasks,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )

            Spacer(Modifier.height(Spacing.lg))

            // ── 6. Daily Habits ──────────────────────────────────────────────
            DailyHabitsSection(modifier = Modifier.padding(horizontal = Spacing.md))

            Spacer(Modifier.height(Spacing.lg))

            // ── 7. Quarterly Goals ───────────────────────────────────────────
            QuarterlyGoalsSection(modifier = Modifier.padding(horizontal = Spacing.md))
        }

        // ── 1. Fixed top-bar (above scrolling content) ───────────────────────
        HomeTopBar(
            onNavigateToNotifications = onNavigateToNotifications,
            onNavigateToProfile = onNavigateToProfile,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 1. Top bar — fixed, rendered above the scroll column
//    Left: app logo icon + "TASKFLOW" label + "Dashboard" title
//    Right: notification bell + avatar circle
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomeTopBar(
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(StSurface.copy(alpha = 0.95f))
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = Spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Logo + wordmark
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(StPrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_check_circle),
                    contentDescription = "TaskFlow Logo",
                    tint = StOnSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = "TASKFLOW",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = StPrimary
                )
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = StOnSurface
                )
            }
        }

        // Action icons
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Notification bell
            IconButton(
                onClick = onNavigateToNotifications,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_bell),
                    contentDescription = "Notifications",
                    tint = StOnSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            // Avatar circle
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(StPrimary)
                    .clickable { onNavigateToProfile() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_nav_profile_filled),
                    contentDescription = "View Profile",
                    tint = StOnSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. Greeting section
//    Row 1: sync indicator dot + "All changes synced • Offline ready" + "Week [N]" chip
//    Row 2: "Good morning, Alex" headline + date text + calendar icon
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun GreetingSection(
    userName: String = "TaskFlow User",
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    val weekNumber = remember { today.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR) }
    val formattedDate = remember {
        today.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Sync status row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(StTertiary)
                )
                Text(
                    text = "All changes synced • Offline ready",
                    style = MaterialTheme.typography.labelMedium,
                    color = StOnSurfaceVariant
                )
            }
            // Week badge
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = StSurfaceContainerHigh
            ) {
                Text(
                    text = "Week $weekNumber",
                    style = MaterialTheme.typography.labelSmall,
                    color = StOnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // Name + date + calendar icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "Good morning, $userName",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    ),
                    color = StOnSurface
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StOnSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(StSurfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_calendar),
                    contentDescription = "Calendar",
                    tint = StPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. Metrics grid — Tasks / Focus / Habits in a 3-column row
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun MetricsGrid(
    tasks: List<Task>,
    modifier: Modifier = Modifier
) {
    val completedCount = tasks.count { it.isCompleted }
    val totalCount = tasks.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0.62f
    val taskValue = if (totalCount > 0) "$completedCount/$totalCount" else "5/8"

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        MetricCard(
            label = "Tasks",
            value = taskValue,
            subLabel = "Done",
            progress = progress,
            accentColor = StPrimary,
            iconRes = R.drawable.ic_checklist,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            label = "Focus",
            value = "1h 45m",
            subLabel = null,
            progress = 0.58f,
            accentColor = StSecondary,
            iconRes = R.drawable.ic_timer,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            label = "Habits",
            value = "4/5",
            subLabel = "Active",
            progress = 0.80f,
            accentColor = StTertiary,
            iconRes = R.drawable.ic_flame,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    subLabel: String?,
    progress: Float,
    accentColor: Color,
    iconRes: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(StSurfaceContainerLow)
            .padding(Spacing.smMd),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Label row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = StOnSurfaceVariant
            )
            Icon(
                imageVector = ImageVector.vectorResource(iconRes),
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
        }
        // Value
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = StOnSurface
            )
            if (subLabel != null) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = StOnSurfaceVariant
                )
            }
        }
        // Mini progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(StSurfaceContainerHighest)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(accentColor)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. Deep Work Focus Banner
//    Header: bolt icon + "Focus Mode" label + "Deep Work Session" title + "25m Block" chip
//    Content row: target task name + 25:00 timer display
//    CTA: "Start Session" button (cobalt primary, full-width)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun DeepWorkBanner(
    tasks: List<Task> = emptyList(),
    isFocusTimerRunning: Boolean = false,
    focusTimerDisplay: String? = null,
    onStartSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Pick the first incomplete task or fallback cleanly
    val targetTaskTitle = tasks.firstOrNull { !it.isCompleted }?.title ?: "Free focus session"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StSurfaceContainerLow)
            .clickable { onStartSession() }
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.smMd)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(StSurfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_timer),
                        contentDescription = null,
                        tint = if (isFocusTimerRunning) StTertiary else StPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isFocusTimerRunning) "POMODORO • RUNNING" else "POMODORO • FOCUS TIMER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isFocusTimerRunning) StTertiary else StPrimary
                    )
                    Text(
                        text = "Deep Work Session",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = StOnSurface
                    )
                }
            }
            // Block duration chip
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = StSurfaceContainerHigh
            ) {
                Text(
                    text = if (isFocusTimerRunning) "Active" else "25m Block",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFocusTimerRunning) StTertiary else StOnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Task + timer row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(StSurfaceContainer)
                .padding(Spacing.smMd),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Target Task",
                    style = MaterialTheme.typography.labelSmall,
                    color = StOnSurfaceVariant
                )
                Text(
                    text = targetTaskTitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = StOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = focusTimerDisplay ?: "25:00",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = if (isFocusTimerRunning) StTertiary else StOnSurface
            )
        }

        // CTA button
        Button(
            onClick = onStartSession,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = StPrimaryContainer,
                contentColor = StOnSurface
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_play_arrow),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(Spacing.sm))
            Text(
                text = if (focusTimerDisplay != null) "Open Focus Timer" else "Start Focus Timer",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5. Today's Tasks
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TodaysTasksSection(
    tasks: List<Task>,
    isLoading: Boolean,
    errorMessage: String?,
    onToggleTask: (Task) -> Unit,
    onRetry: () -> Unit,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Tasks",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StOnSurface
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = StSurfaceContainerHigh
                ) {
                    val remaining = tasks.count { !it.isCompleted }
                    Text(
                        text = if (tasks.isEmpty()) "3 remaining" else if (remaining == 0) "All done!" else "$remaining remaining",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = StOnSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.clickable { onViewAll() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = StPrimary
                )
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = StPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (isLoading && tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StSurfaceContainerLow)
                    .padding(Spacing.lg),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = StPrimary,
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = "Loading tasks…",
                        style = MaterialTheme.typography.bodySmall,
                        color = StTextMuted
                    )
                }
            }
        } else if (errorMessage != null && tasks.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StSurfaceContainerLow)
                    .padding(Spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusError
                )
                TextButton(onClick = onRetry) {
                    Text(text = "Retry", color = StPrimary)
                }
            }
        } else if (tasks.isEmpty()) {
            // Display reference tasks as defaults when no tasks yet from backend
            ReferenceTasksList(onToggleTask = onToggleTask)
        } else {
            // Show up to 5 real tasks from repository
            tasks.take(5).forEachIndexed { index, task ->
                TaskRow(
                    task = task,
                    index = index,
                    onToggle = { onToggleTask(task) }
                )
            }
        }
    }
}

@Composable
private fun ReferenceTasksList(onToggleTask: (Task) -> Unit) {
    val sampleTasks = remember {
        listOf(
            Task(
                id = "ref_1",
                title = "Finalize Q4 Architecture Roadmap",
                isCompleted = false,
                priority = TaskPriority.HIGH
            ),
            Task(
                id = "ref_2",
                title = "Review pull request #142 for Auth service",
                isCompleted = false,
                priority = TaskPriority.MEDIUM
            ),
            Task(
                id = "ref_3",
                title = "Weekly team retrospective sync",
                isCompleted = false,
                priority = TaskPriority.MEDIUM
            ),
            Task(
                id = "ref_4",
                title = "Daily Standup & Slack triage",
                isCompleted = true,
                priority = TaskPriority.LOW
            )
        )
    }

    val taskState = remember { mutableStateMapOf<String, Boolean>("ref_4" to true) }

    sampleTasks.forEachIndexed { index, task ->
        val isCompleted = taskState[task.id] ?: false
        val currentTask = task.copy(isCompleted = isCompleted)
        TaskRow(
            task = currentTask,
            index = index,
            onToggle = {
                val newState = !isCompleted
                taskState[task.id] = newState
                onToggleTask(currentTask.copy(isCompleted = newState))
            }
        )
    }
}

@Composable
private fun TaskRow(
    task: Task,
    index: Int = 0,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val highPriorityBg = StErrorContainer.copy(alpha = 0.4f)
    val defaultTime = when (index % 4) {
        0 -> "11:30 AM"
        1 -> "2:00 PM"
        2 -> "4:15 PM"
        else -> "9:00 AM"
    }
    val defaultCategory = when (index % 4) {
        0 -> "Work"
        1 -> "Dev"
        2 -> "Team"
        else -> "Routine"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (task.isCompleted) StSurfaceContainerLow.copy(alpha = 0.6f) else StSurfaceContainerLow)
            .clickable { onToggle() }
            .padding(Spacing.smMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.smMd)
    ) {
        // Checkbox (24×24 dp, rounded 4dp)
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (task.isCompleted) StPrimaryContainer else StSurfaceContainerHighest)
                .then(
                    if (!task.isCompleted) Modifier.border(1.dp, StOutlineVariant, RoundedCornerShape(4.dp))
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (task.isCompleted) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_check),
                    contentDescription = "Done",
                    tint = StOnSurface,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Task details
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = if (task.isCompleted) StOnSurfaceVariant else StOnSurface,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Time badge with schedule icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_schedule),
                        contentDescription = null,
                        tint = if (task.isCompleted) StOutline else StOnSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = defaultTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (task.isCompleted) StOutline else StOnSurfaceVariant
                    )
                }

                // Category badge
                TaskChip(
                    label = defaultCategory,
                    bgColor = StSurfaceContainerHigh,
                    textColor = if (task.isCompleted) StOutline else StOnSurfaceVariant
                )

                // Priority badge
                if (task.priority == TaskPriority.HIGH) {
                    TaskChip(label = "High", bgColor = highPriorityBg, textColor = StError)
                } else if (!task.isCompleted) {
                    TaskChip(label = "Normal", bgColor = StSurfaceContainerHigh, textColor = StOnSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun TaskChip(label: String, bgColor: Color, textColor: Color) {
    Surface(shape = RoundedCornerShape(999.dp), color = bgColor) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 6. Daily Habits — 2×2 grid with interactive toggles
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DailyHabitsSection(modifier: Modifier = Modifier) {
    var habit1Completed by remember { mutableStateOf(true) }  // Morning Workout — pre-completed
    var habit2Completed by remember { mutableStateOf(true) }  // Read 20 Pages — pre-completed
    var habit3Completed by remember { mutableStateOf(false) } // Review PRs — pending, interactive tap-to-complete

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        // Header with streak badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daily Habits",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = StOnSurface
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = StTertiaryContainer.copy(alpha = 0.3f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_flame),
                        contentDescription = null,
                        tint = StTertiary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "12 Streak",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StTertiary
                    )
                }
            }
        }

        // 2×2 grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            HabitCard(
                name = "Morning Workout",
                streakLabel = "12-day streak",
                iconRes = R.drawable.ic_fitness,
                isCompleted = habit1Completed,
                accentColor = StTertiary,
                onToggle = { habit1Completed = !habit1Completed },
                modifier = Modifier.weight(1f)
            )
            HabitCard(
                name = "Read 20 Pages",
                streakLabel = "5-day streak",
                iconRes = R.drawable.ic_menu_book,
                isCompleted = habit2Completed,
                accentColor = StTertiary,
                onToggle = { habit2Completed = !habit2Completed },
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            // Pending tap-to-complete habit
            HabitCard(
                name = "Review PRs",
                streakLabel = if (habit3Completed) "Completed • 9d streak" else "Tap to complete • 8d",
                iconRes = R.drawable.ic_code,
                isCompleted = habit3Completed,
                accentColor = StTertiary,
                onToggle = { habit3Completed = !habit3Completed },
                modifier = Modifier.weight(1f)
            )
            // Counter habit (Hydration 6/8)
            HydrationHabitCard(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun HabitCard(
    name: String,
    streakLabel: String,
    iconRes: Int,
    isCompleted: Boolean,
    accentColor: Color,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(StSurfaceContainerLow)
            .clickable { onToggle() }
            .padding(Spacing.smMd),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isCompleted) StTertiaryContainer.copy(alpha = 0.4f)
                        else StSurfaceContainerHigh
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(iconRes),
                    contentDescription = null,
                    tint = if (isCompleted) accentColor else StOnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
            // Completion indicator
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) accentColor else StSurfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_check),
                        contentDescription = "Completed",
                        tint = StOnTertiary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = StOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = streakLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (isCompleted) accentColor else StOnSurfaceVariant
            )
        }
    }
}

@Composable
private fun HydrationHabitCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(StSurfaceContainerLow)
            .padding(Spacing.smMd),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(StSecondaryContainer.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_water_drop),
                    contentDescription = null,
                    tint = StSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = "6/8",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = StSecondary
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Hydration",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = StOnSurface
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(StSurfaceContainerHighest)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(StSecondary)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 7. Quarterly Goals section
// ─────────────────────────────────────────────────────────────────────────────

private data class GoalItem(
    val title: String,
    val description: String,
    val progress: Float,
    val progressLabel: String,
    val iconRes: Int,
    val metaLeft: String,
    val metaRight: String,
    val accentColor: Color
)

private val defaultReferenceGoals = listOf(
    GoalItem(
        title = "Launch Mobile App MVP",
        description = "TaskFlow Android Play Store deployment",
        progress = 0.78f,
        progressLabel = "78%",
        iconRes = R.drawable.ic_flag,
        metaLeft = "Core features done",
        metaRight = "12 days left",
        accentColor = StPrimary
    ),
    GoalItem(
        title = "Read 12 Technical Books",
        description = "Systems architecture & distributed design",
        progress = 0.58f,
        progressLabel = "7/12",
        iconRes = R.drawable.ic_auto_stories,
        metaLeft = "Designing Data-Intensive Apps",
        metaRight = "5 books to go",
        accentColor = StTertiary
    ),
)

@Composable
private fun QuarterlyGoalsSection(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quarterly Goals",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = StOnSurface
            )
            Text(
                text = "Q4 Targets",
                style = MaterialTheme.typography.labelMedium,
                color = StOnSurfaceVariant
            )
        }

        // Goal cards
        defaultReferenceGoals.forEach { goal ->
            GoalCard(goal = goal)
        }
    }
}

@Composable
private fun GoalCard(goal: GoalItem, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StSurfaceContainerLow)
            .padding(Spacing.smMd),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Title + progress label
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = StOnSurface
                )
                Text(
                    text = goal.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = StOnSurfaceVariant
                )
            }
            Text(
                text = goal.progressLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = goal.accentColor
            )
        }
        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(StSurfaceContainerHighest)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(goal.progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(goal.accentColor)
            )
        }
        // Footer metadata
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(goal.iconRes),
                    contentDescription = null,
                    tint = StOnSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = goal.metaLeft,
                    style = MaterialTheme.typography.labelSmall,
                    color = StOnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = goal.metaRight,
                style = MaterialTheme.typography.labelSmall,
                color = StOnSurfaceVariant
            )
        }
    }
}
