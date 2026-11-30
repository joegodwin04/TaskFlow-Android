package com.joegodwin.taskflow.feature.goals

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.ui.components.ErrorState
import com.joegodwin.taskflow.core.ui.components.LoadingState
import com.joegodwin.taskflow.domain.model.Goal
import com.joegodwin.taskflow.ui.theme.BorderActive
import com.joegodwin.taskflow.ui.theme.BorderSubtle
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.StOnSurface
import com.joegodwin.taskflow.ui.theme.StOnSurfaceVariant
import com.joegodwin.taskflow.ui.theme.StOutline
import com.joegodwin.taskflow.ui.theme.StPrimary
import com.joegodwin.taskflow.ui.theme.StSurface
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHigh
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHighest
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerLow
import com.joegodwin.taskflow.ui.theme.StTertiary
import com.joegodwin.taskflow.ui.theme.StTextMuted
import com.joegodwin.taskflow.ui.theme.StatusError

/**
 * Goals Screen — Stitch Design layout for user Goals.
 * Features:
 *  - Goals List with Progress Indicators
 *  - Quick Increment (+1) / Decrement (-1)
 *  - Goal Creation & Edit Modal Bottom Sheet
 *  - Goal Deletion
 *  - Empty / Loading / Error states
 */
@OptIn(ExperimentalMaterial3Api::class)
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

    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<Goal?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Surface user feedback / snackbar messages
    LaunchedEffect(uiState.userFeedback) {
        uiState.userFeedback?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        containerColor = StSurface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingGoal = null
                    showGoalSheet = true
                },
                shape = CircleShape,
                containerColor = StPrimary,
                contentColor = Color.White,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Goal",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Fixed top-bar
                GoalsTopBar(onAddClick = {
                    editingGoal = null
                    showGoalSheet = true
                })

                if (uiState.isLoading && uiState.goals.isEmpty()) {
                    LoadingState()
                } else if (uiState.errorMessage != null && uiState.goals.isEmpty()) {
                    ErrorState(
                        message = uiState.errorMessage!!,
                        onRetry = viewModel::refresh
                    )
                } else if (uiState.goals.isEmpty()) {
                    GoalsEmptyState(onAddClick = {
                        editingGoal = null
                        showGoalSheet = true
                    })
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        item {
                            Spacer(Modifier.height(Spacing.xs))
                            GoalsSummaryHeader(goals = uiState.goals)
                            Spacer(Modifier.height(Spacing.sm))
                        }

                        items(uiState.goals, key = { it.id }) { goal ->
                            GoalCard(
                                goal = goal,
                                onIncrement = { viewModel.incrementGoal(goal) },
                                onDecrement = { viewModel.decrementGoal(goal) },
                                onEdit = {
                                    editingGoal = goal
                                    showGoalSheet = true
                                },
                                onDelete = { viewModel.deleteGoal(goal.id) }
                            )
                        }

                        item {
                            Spacer(Modifier.height(80.dp)) // Clearance for FAB
                        }
                    }
                }
            }
        }
    }

    if (showGoalSheet) {
        GoalFormSheet(
            goal = editingGoal,
            sheetState = sheetState,
            isSubmitting = uiState.isCreating,
            onDismiss = { showGoalSheet = false },
            onSubmit = { title, icon, color, target, unit, dueDate ->
                if (editingGoal == null) {
                    viewModel.createGoal(title, icon, color, target, unit, dueDate) {
                        showGoalSheet = false
                    }
                } else {
                    viewModel.updateGoal(
                        id = editingGoal!!.id,
                        title = title,
                        icon = icon,
                        color = color,
                        target = target,
                        current = editingGoal!!.current,
                        unit = unit,
                        dueDate = dueDate
                    ) {
                        showGoalSheet = false
                    }
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun GoalsTopBar(onAddClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StSurfaceContainerHigh.copy(alpha = 0.92f))
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = Spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Goals",
            style = MaterialTheme.typography.headlineSmall,
            color = StOnSurface,
            fontWeight = FontWeight.SemiBold
        )

        IconButton(onClick = onAddClick) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "New Goal",
                tint = StPrimary
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun GoalsSummaryHeader(goals: List<Goal>) {
    val total = goals.size
    val completed = goals.count { it.isCompleted }
    val inProgress = total - completed

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        SummaryMiniCard(
            title = "Total",
            value = total.toString(),
            color = StPrimary,
            modifier = Modifier.weight(1f)
        )
        SummaryMiniCard(
            title = "Completed",
            value = completed.toString(),
            color = StTertiary,
            modifier = Modifier.weight(1f)
        )
        SummaryMiniCard(
            title = "In Progress",
            value = inProgress.toString(),
            color = StOutline,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryMiniCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = StOnSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun GoalCard(
    goal: Goal,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val accentColor = remember(goal.color) {
        try {
            Color(android.graphics.Color.parseColor(goal.color))
        } catch (_: Exception) {
            StPrimary
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
        ) {
            // Header Row: Icon + Title + Options Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accentColor.copy(alpha = 0.2f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = goal.icon, fontSize = 20.sp)
                        }
                    }

                    Column {
                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = StOnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!goal.dueDate.isNullOrBlank()) {
                            Text(
                                text = "Due ${goal.dueDate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StTextMuted
                            )
                        }
                    }
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Goal options",
                            tint = StOnSurfaceVariant
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = StatusError) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = StatusError) },
                            onClick = {
                                showMenu = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(Spacing.sm))

            // Progress Text Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${goal.current} / ${goal.target} ${goal.unit}".trim(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = StOnSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${(goal.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (goal.isCompleted) StTertiary else accentColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(Spacing.xs))

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(StSurfaceContainerHighest)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = goal.progress)
                        .fillMaxSize()
                        .background(if (goal.isCompleted) StTertiary else accentColor)
                )
            }

            Spacer(Modifier.height(Spacing.md))

            // Quick Actions: Decrement (-1), Increment (+1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onDecrement,
                    shape = RoundedCornerShape(8.dp),
                    color = StSurfaceContainerHighest,
                    enabled = goal.current > 0
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "-1",
                            color = if (goal.current > 0) StOnSurface else StTextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(Modifier.width(Spacing.sm))

                Surface(
                    onClick = onIncrement,
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor,
                    enabled = goal.current < goal.target
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+1",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalFormSheet(
    goal: Goal?,
    sheetState: SheetState,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (title: String, icon: String, color: String, target: Int, unit: String, dueDate: String) -> Unit
) {
    var title by remember(goal) { mutableStateOf(goal?.title ?: "") }
    var icon by remember(goal) { mutableStateOf(goal?.icon ?: "🎯") }
    var color by remember(goal) { mutableStateOf(goal?.color ?: "#7c6af7") }
    var targetText by remember(goal) { mutableStateOf((goal?.target ?: 10).toString()) }
    var unit by remember(goal) { mutableStateOf(goal?.unit ?: "tasks") }
    var dueDate by remember(goal) { mutableStateOf(goal?.dueDate ?: "") }

    val presetIcons = listOf("🎯", "🚀", "📚", "🔥", "💪", "💧", "⏱️", "⭐")
    val presetColors = listOf("#7c6af7", "#f43f5e", "#22d3ee", "#f59e0b", "#10b981", "#ec4899")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StSurfaceContainerLow,
        contentColor = StOnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text(
                text = if (goal == null) "New Goal" else "Edit Goal",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = StOnSurface
            )

            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                placeholder = { Text("e.g., Complete 50 tasks") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BorderActive,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = StOnSurface,
                    unfocusedTextColor = StOnSurface
                )
            )

            // Icon Selector
            Column {
                Text(text = "ICON", style = MaterialTheme.typography.labelSmall, color = StTextMuted)
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    presetIcons.forEach { emoji ->
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (icon == emoji) StPrimary.copy(alpha = 0.3f) else StSurfaceContainerHigh)
                                .border(
                                    width = 1.dp,
                                    color = if (icon == emoji) StPrimary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { icon = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 18.sp)
                        }
                    }
                }
            }

            // Target & Unit
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { char -> char.isDigit() } },
                    label = { Text("Target") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BorderActive,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = StOnSurface,
                        unfocusedTextColor = StOnSurface
                    )
                )

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit") },
                    placeholder = { Text("tasks, days, hrs") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BorderActive,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = StOnSurface,
                        unfocusedTextColor = StOnSurface
                    )
                )
            }

            // Color Picker
            Column {
                Text(text = "ACCENT COLOR", style = MaterialTheme.typography.labelSmall, color = StTextMuted)
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    presetColors.forEach { hex ->
                        val parsedColor = try {
                            Color(android.graphics.Color.parseColor(hex))
                        } catch (_: Exception) {
                            StPrimary
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parsedColor)
                                .border(
                                    width = 2.dp,
                                    color = if (color == hex) StOnSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { color = hex }
                        )
                    }
                }
            }

            // Submit Button
            Button(
                onClick = {
                    val targetNum = targetText.toIntOrNull() ?: 10
                    onSubmit(title, icon, color, targetNum, unit, dueDate)
                },
                enabled = !isSubmitting && title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StPrimary,
                    contentColor = Color.White
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                } else {
                    Text(
                        text = if (goal == null) "Create Goal" else "Save Changes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun GoalsEmptyState(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🎯", fontSize = 64.sp)
        Spacer(Modifier.height(Spacing.md))
        Text(
            text = "No Goals Yet",
            style = MaterialTheme.typography.titleLarge,
            color = StOnSurface,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = "Set long-term targets and track your progress over time.",
            style = MaterialTheme.typography.bodyMedium,
            color = StOnSurfaceVariant,
            modifier = Modifier.padding(horizontal = Spacing.md)
        )
        Spacer(Modifier.height(Spacing.lg))
        Button(
            onClick = onAddClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StPrimary)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(Spacing.xs))
            Text(text = "Create Your First Goal", fontWeight = FontWeight.Bold)
        }
    }
}
