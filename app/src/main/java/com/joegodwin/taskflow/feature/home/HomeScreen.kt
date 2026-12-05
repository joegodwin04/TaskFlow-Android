package com.joegodwin.taskflow.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.ui.components.EditorialCheckbox
import com.joegodwin.taskflow.core.ui.components.EditorialPriorityPill
import com.joegodwin.taskflow.core.ui.components.EditorialProgressBar
import com.joegodwin.taskflow.core.ui.components.ErrorState
import com.joegodwin.taskflow.core.ui.components.LoadingState
import com.joegodwin.taskflow.core.ui.components.PaperHairlineList
import com.joegodwin.taskflow.core.ui.components.SectionHeader
import com.joegodwin.taskflow.core.ui.components.TaskFlowCard
import com.joegodwin.taskflow.core.ui.components.TaskFlowOutlineButton
import com.joegodwin.taskflow.core.ui.components.TaskFlowPrimaryButton
import com.joegodwin.taskflow.domain.model.Goal
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.domain.model.TaskPriority
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.paperColors
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Home Screen — Paper Editorial Refined layout.
 * Backed by [HomeViewModel] for real tasks, goals, and authenticated user greeting.
 */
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

    val todayFormatted = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
    }
    val greetingPrefix = remember {
        when (LocalTime.now().hour) {
            in 0..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val userInitials = remember(uiState.userName) {
        val parts = uiState.userName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        when {
            parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "TF"
        }
    }

    val pendingTasks = remember(uiState.tasks) { uiState.tasks.filter { !it.isCompleted } }
    val completedCount = uiState.tasks.size - pendingTasks.size
    val totalCount = uiState.tasks.size
    val progressPercent = if (totalCount > 0) (completedCount * 100 / totalCount) else 0
    val nextTask = pendingTasks.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screenHorizontal)
            .padding(top = Spacing.xs, bottom = 80.dp)
    ) {
        // Quiet editorial utility bar (brand + notifications + profile avatar)
        HomeTopUtilityRow(
            initials = userInitials,
            onNavigateToNotifications = onNavigateToNotifications,
            onNavigateToProfile = onNavigateToProfile
        )

        Spacer(Modifier.height(Spacing.xs))

        // Date & editorial greeting masthead
        Text(
            text = todayFormatted,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "$greetingPrefix, ${uiState.userName}.",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        val leadText = when {
            uiState.isLoading && uiState.tasks.isEmpty() -> "Loading your plan for today…"
            pendingTasks.isNotEmpty() -> {
                val noun = if (pendingTasks.size == 1) "task" else "tasks"
                "${pendingTasks.size} $noun left today · focus on what matters most."
            }
            uiState.tasks.isNotEmpty() -> "Everything planned for today is done."
            else -> "Three things matter most today."
        }
        Text(
            text = leadText,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(Spacing.md))

        // Paper Editorial "Up next" left-accent callout (.next)
        UpNextFocusCallout(
            nextTask = nextTask,
            isFocusTimerRunning = isFocusTimerRunning,
            focusTimerDisplay = focusTimerDisplay,
            onStartFocusSession = onStartFocusSession,
            onViewTasks = onNavigateToTasks
        )

        // Today progress & tasks list (.card.lst)
        SectionHeader(
            title = "Today",
            actionText = "All tasks",
            onActionClick = onNavigateToTasks
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$completedCount of $totalCount done",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "$progressPercent%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        EditorialProgressBar(
            progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
        )
        Spacer(Modifier.height(Spacing.sm))

        when {
            uiState.isLoading && uiState.tasks.isEmpty() -> {
                LoadingState(isFullScreen = false, showSkeleton = true)
            }
            uiState.errorMessage != null && uiState.tasks.isEmpty() -> {
                ErrorState(
                    message = uiState.errorMessage!!,
                    title = "Couldn't load your tasks",
                    onRetry = viewModel::refresh
                )
            }
            uiState.tasks.isEmpty() -> {
                TaskFlowCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "A clear day.",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Nothing planned yet. Tap + to add a task.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                val orderedTasks = remember(uiState.tasks) {
                    (uiState.tasks.filter { !it.isCompleted } + uiState.tasks.filter { it.isCompleted })
                        .take(4)
                }
                PaperHairlineList {
                    orderedTasks.forEachIndexed { index, task ->
                        EditorialHomeTaskRow(
                            task = task,
                            onToggle = { viewModel.toggleTaskCompletion(task) },
                            onOpenTasks = onNavigateToTasks
                        )
                        if (index < orderedTasks.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.paperColors.line
                            )
                        }
                    }
                }
            }
        }

        // Daily habits (local sample UI — preserved as in existing HomeScreen)
        SectionHeader(title = "Habits")
        SampleDailyHabitsList()

        // Active Goal in focus (uses real goals from HomeViewModel when loaded)
        SectionHeader(title = "Goal in focus")
        val featuredGoal = uiState.goals.firstOrNull { !it.isCompleted } ?: uiState.goals.firstOrNull()
        if (featuredGoal != null) {
            GoalInFocusBlock(goal = featuredGoal)
        } else {
            Text(
                text = "No active goals yet. Add one in the Goals tab.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Calm editorial weekly story summary
        SectionHeader(title = "This week")
        Text(
            text = if (totalCount > 0) {
                "You have completed $completedCount of $totalCount tasks ($progressPercent%). " +
                    "Stay steady with focused blocks to finish the remaining ${pendingTasks.size}."
            } else {
                "Start a 25-minute focus block or add your top priority for the day."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun HomeTopUtilityRow(
    initials: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "TaskFlow",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onNavigateToNotifications,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_bell),
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onNavigateToProfile),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.paperColors.tint)
                        .border(1.dp, MaterialTheme.paperColors.line, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun UpNextFocusCallout(
    nextTask: Task?,
    isFocusTimerRunning: Boolean,
    focusTimerDisplay: String?,
    onStartFocusSession: () -> Unit,
    onViewTasks: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // 3 dp left accent border (.next)
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val eyebrow = if (isFocusTimerRunning) "POMODORO • RUNNING" else "UP NEXT"
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = nextTask?.title ?: "Deep Work Session",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val priorityText = when (nextTask?.priority) {
                TaskPriority.HIGH -> "High priority"
                TaskPriority.LOW -> "Low priority"
                else -> "Medium priority"
            }
            val subline = if (isFocusTimerRunning && !focusTimerDisplay.isNullOrBlank()) {
                "$focusTimerDisplay remaining · $priorityText"
            } else {
                "25 min block · $priorityText"
            }
            Text(
                text = subline,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(Spacing.xs))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TaskFlowPrimaryButton(
                    text = if (isFocusTimerRunning) "Open focus" else "Start focus",
                    onClick = onStartFocusSession,
                    fillWidth = false
                )
                TaskFlowOutlineButton(
                    text = "Tasks",
                    onClick = onViewTasks,
                    fillWidth = false
                )
            }
        }
    }
}

@Composable
private fun EditorialHomeTaskRow(
    task: Task,
    onToggle: () -> Unit,
    onOpenTasks: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onOpenTasks)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        EditorialCheckbox(
            checked = task.isCompleted,
            onCheckedChange = onToggle
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 6.dp)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (task.isCompleted) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val meta = buildString {
                append(task.category.replaceFirstChar { it.uppercase() })
                if (!task.description.isNullOrBlank()) {
                    append(" · ")
                    append(task.description)
                }
            }
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(Spacing.xs))
        EditorialPriorityPill(priority = task.priority)
    }
}

@Composable
private fun SampleDailyHabitsList() {
    var workoutDone by remember { mutableStateOf(true) }
    var readingDone by remember { mutableStateOf(true) }
    var reviewsDone by remember { mutableStateOf(false) }
    var waterGlasses by remember { mutableIntStateOf(6) }

    val items = listOf(
        Triple("Morning Workout", "12-day streak", workoutDone) to { workoutDone = !workoutDone },
        Triple("Read 20 Pages", "5-day streak", readingDone) to { readingDone = !readingDone },
        Triple("Review PRs", "8-day streak", reviewsDone) to { reviewsDone = !reviewsDone },
        Triple("Drink 8 Glasses", "$waterGlasses / 8 glasses", waterGlasses >= 8) to {
            waterGlasses = if (waterGlasses >= 8) 6 else waterGlasses + 1
        }
    )

    PaperHairlineList {
        items.forEachIndexed { index, (data, onToggle) ->
            val (name, streak, checked) = data
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clickable(onClick = onToggle)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EditorialCheckbox(
                    checked = checked,
                    onCheckedChange = onToggle
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (checked) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        }
                    )
                    Text(
                        text = streak,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (index < items.lastIndex) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.paperColors.line)
            }
        }
    }
}

@Composable
private fun GoalInFocusBlock(goal: Goal) {
    val percent = (goal.progress * 100).toInt().coerceIn(0, 100)
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.paperColors.line)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dueText = goal.dueDate?.takeIf { it.isNotBlank() }
                Text(
                    text = if (dueText != null) "Due $dueText" else "Active goal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = goal.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${goal.current} of ${goal.target} ${goal.unit}".trim(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            EditorialProgressBar(progress = goal.progress)
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.paperColors.line)
    }
}
