package com.joegodwin.taskflow.feature.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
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
import com.joegodwin.taskflow.core.ui.components.TaskFlowOutlineButton
import com.joegodwin.taskflow.core.ui.components.TaskFlowPrimaryButton
import com.joegodwin.taskflow.core.ui.components.TaskFlowTextField
import com.joegodwin.taskflow.domain.model.Goal
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.paperColors
import kotlin.math.roundToInt

/**
 * Goals Screen — Paper Editorial Refined layout.
 * Preserves [GoalsViewModel] CRUD, +1/-1 increment/decrement, and snackbar feedback.
 */
@Composable
fun GoalsScreen(
    navController: NavController? = null,
    viewModel: GoalsViewModel = viewModel(
        factory = GoalsViewModelFactory(
            RepositoryProvider.getGoalRepository(LocalContext.current)
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<Goal?>(null) }

    LaunchedEffect(uiState.userFeedback) {
        val feedback = uiState.userFeedback
        if (!feedback.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedback)
            viewModel.clearFeedback()
        }
    }

    val activeGoals = uiState.goals.filter { !it.isCompleted }
    val completedGoals = uiState.goals.filter { it.isCompleted }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 72.dp)
            ) { data ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.smMd)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Editorial header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = Spacing.screenHorizontal,
                        end = Spacing.screenHorizontal,
                        top = Spacing.smMd,
                        bottom = Spacing.xs
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Goals",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${activeGoals.size} active · ${completedGoals.size} completed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    IconButton(
                        onClick = { viewModel.refresh() },
                        modifier = Modifier.size(Spacing.minTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh goals",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = Spacing.minTouchTarget)
                            .clip(CircleShape)
                            .background(MaterialTheme.paperColors.tint)
                            .border(1.dp, MaterialTheme.paperColors.line, CircleShape)
                            .clickable { showCreateSheet = true }
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "New goal",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.paperColors.line
            )

            when {
                uiState.isLoading && uiState.goals.isEmpty() -> {
                    LoadingState(
                        modifier = Modifier.fillMaxSize(),
                        isFullScreen = true,
                        showSkeleton = true
                    )
                }

                uiState.errorMessage != null && uiState.goals.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(Spacing.screenHorizontal),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorState(
                            message = uiState.errorMessage ?: "Couldn't load goals.",
                            onRetry = { viewModel.refresh() }
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = Spacing.screenHorizontal,
                            end = Spacing.screenHorizontal,
                            top = Spacing.md,
                            bottom = 84.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        item(key = "stats_strip") {
                            EditorialStatStrip(
                                items = listOf(
                                    EditorialStatItem("${uiState.goals.size}", "Total"),
                                    EditorialStatItem("${activeGoals.size}", "Active"),
                                    EditorialStatItem("${completedGoals.size}", "Completed")
                                )
                            )
                        }

                        if (uiState.goals.isEmpty()) {
                            item(key = "empty_goals") {
                                GoalsEmptyEditorialCard(
                                    onCreateClick = { showCreateSheet = true }
                                )
                            }
                        } else {
                            if (activeGoals.isNotEmpty()) {
                                item(key = "active_header") {
                                    EditorialGroupHeader(
                                        title = "Active",
                                        modifier = Modifier.padding(top = Spacing.xs)
                                    )
                                }
                                items(activeGoals, key = { it.id }) { goal ->
                                    GoalEditorialCard(
                                        goal = goal,
                                        onIncrement = { viewModel.incrementGoal(goal) },
                                        onDecrement = { viewModel.decrementGoal(goal) },
                                        onEdit = { editingGoal = goal },
                                        onDelete = { viewModel.deleteGoal(goal.id) }
                                    )
                                }
                            }

                            if (completedGoals.isNotEmpty()) {
                                item(key = "completed_header") {
                                    EditorialGroupHeader(
                                        title = "Completed",
                                        modifier = Modifier.padding(top = Spacing.xs)
                                    )
                                }
                                items(completedGoals, key = { it.id }) { goal ->
                                    GoalEditorialCard(
                                        goal = goal,
                                        onIncrement = { viewModel.incrementGoal(goal) },
                                        onDecrement = { viewModel.decrementGoal(goal) },
                                        onEdit = { editingGoal = goal },
                                        onDelete = { viewModel.deleteGoal(goal.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        GoalFormSheet(
            initialGoal = null,
            isSubmitting = uiState.isCreating,
            onDismiss = { showCreateSheet = false },
            onSubmit = { title, icon, target, _, unit, dueDate ->
                viewModel.createGoal(
                    title = title,
                    icon = icon,
                    color = "#A8620E",
                    target = target,
                    unit = unit,
                    dueDate = dueDate,
                    onSuccess = { showCreateSheet = false }
                )
            }
        )
    }

    editingGoal?.let { goalToEdit ->
        GoalFormSheet(
            initialGoal = goalToEdit,
            isSubmitting = uiState.isCreating,
            onDismiss = { editingGoal = null },
            onSubmit = { title, icon, target, current, unit, dueDate ->
                viewModel.updateGoal(
                    id = goalToEdit.id,
                    title = title,
                    icon = icon,
                    color = goalToEdit.color,
                    target = target,
                    current = current,
                    unit = unit,
                    dueDate = dueDate,
                    onSuccess = { editingGoal = null }
                )
            }
        )
    }
}

@Composable
private fun GoalEditorialCard(
    goal: Goal,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val percent = (goal.progress * 100f).roundToInt()
    val unitSuffix = if (goal.unit.isNotBlank()) " ${goal.unit}" else ""

    TaskFlowCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (goal.isCompleted) {
            MaterialTheme.paperColors.tint
        } else {
            MaterialTheme.colorScheme.surface
        },
        contentPadding = Spacing.mdLg
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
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
                        text = goal.icon.ifBlank { "🎯" },
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                when {
                    goal.isCompleted -> {
                        Text(
                            text = "Completed",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.paperColors.chartSecondary
                        )
                    }
                    !goal.dueDate.isNullOrBlank() -> {
                        Text(
                            text = "Due ${goal.dueDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(Spacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Goal options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Delete",
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.xs))

        Text(
            text = goal.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(Spacing.smMd))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "${goal.current} of ${goal.target}$unitSuffix",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (goal.isCompleted) {
                    MaterialTheme.paperColors.chartSecondary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }

        Spacer(modifier = Modifier.height(Spacing.sm))

        EditorialProgressBar(
            progress = goal.progress,
            fillColor = if (goal.isCompleted) {
                MaterialTheme.paperColors.chartSecondary
            } else {
                MaterialTheme.colorScheme.primary
            }
        )

        Spacer(modifier = Modifier.height(Spacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = Spacing.minTouchTarget)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.paperColors.line,
                        shape = CircleShape
                    )
                    .clickable(enabled = goal.current > 0, onClick = onDecrement),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "−1",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (goal.current > 0) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = Spacing.minTouchTarget)
                    .clip(CircleShape)
                    .background(MaterialTheme.paperColors.tint)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        shape = CircleShape
                    )
                    .clickable(onClick = onIncrement),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+1 progress",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun GoalsEmptyEditorialCard(onCreateClick: () -> Unit) {
    TaskFlowCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = Spacing.lg
    ) {
        Text(
            text = "No goals yet",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(Spacing.xs))
        Text(
            text = "Set a steady target — books read, runs completed, or milestones shipped.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(Spacing.md))
        TaskFlowPrimaryButton(
            text = "Create your first goal",
            onClick = onCreateClick,
            fillWidth = false
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalFormSheet(
    initialGoal: Goal?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (title: String, icon: String, target: Int, current: Int, unit: String, dueDate: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val presetIcons = listOf("🎯", "📚", "🏃", "💻", "🧘", "✍️", "🌱", "⭐")

    var title by remember { mutableStateOf(initialGoal?.title.orEmpty()) }
    var icon by remember { mutableStateOf(initialGoal?.icon?.ifBlank { "🎯" } ?: "🎯") }
    var targetText by remember { mutableStateOf((initialGoal?.target ?: 10).toString()) }
    var currentText by remember { mutableStateOf((initialGoal?.current ?: 0).toString()) }
    var unit by remember { mutableStateOf(initialGoal?.unit.orEmpty()) }
    var dueDate by remember { mutableStateOf(initialGoal?.dueDate.orEmpty()) }
    var titleError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.paperColors.line)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Column {
                Text(
                    text = if (initialGoal == null) "New goal" else "Edit goal",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Track measurable progress over time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Icon picker
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    text = "Symbol",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    presetIcons.forEach { emoji ->
                        val selected = emoji == icon
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.paperColors.tint
                                    else MaterialTheme.colorScheme.background
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.paperColors.line,
                                    shape = CircleShape
                                )
                                .clickable { icon = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            TaskFlowTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError != null) titleError = null
                },
                label = "Goal title",
                placeholder = "e.g., Read 12 books",
                isError = titleError != null,
                errorMessage = titleError
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.smMd)
            ) {
                TaskFlowTextField(
                    value = targetText,
                    onValueChange = { input ->
                        targetText = input.filter { it.isDigit() }
                    },
                    label = "Target",
                    placeholder = "10",
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                TaskFlowTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = "Unit",
                    placeholder = "books, km",
                    modifier = Modifier.weight(1f)
                )
            }

            if (initialGoal != null) {
                TaskFlowTextField(
                    value = currentText,
                    onValueChange = { input ->
                        currentText = input.filter { it.isDigit() }
                    },
                    label = "Current progress",
                    placeholder = "0",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            TaskFlowTextField(
                value = dueDate,
                onValueChange = { dueDate = it },
                label = "Target date (optional)",
                placeholder = "e.g., Dec 2026"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(Spacing.smMd)
            ) {
                TaskFlowOutlineButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    fillWidth = false
                )
                TaskFlowPrimaryButton(
                    text = if (initialGoal == null) "Add goal" else "Save changes",
                    isLoading = isSubmitting,
                    onClick = {
                        if (title.isBlank()) {
                            titleError = "Give your goal a title"
                            return@TaskFlowPrimaryButton
                        }
                        val parsedTarget = targetText.toIntOrNull()?.coerceAtLeast(1) ?: 10
                        val parsedCurrent = currentText.toIntOrNull()?.coerceAtLeast(0) ?: 0
                        onSubmit(title, icon, parsedTarget, parsedCurrent, unit, dueDate)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
