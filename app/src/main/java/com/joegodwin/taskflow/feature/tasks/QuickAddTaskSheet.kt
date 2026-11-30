package com.joegodwin.taskflow.feature.tasks

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.domain.model.TaskPriority
import com.joegodwin.taskflow.ui.theme.BorderActive
import com.joegodwin.taskflow.ui.theme.BorderSubtle
import com.joegodwin.taskflow.ui.theme.PriorityHigh
import com.joegodwin.taskflow.ui.theme.PriorityLow
import com.joegodwin.taskflow.ui.theme.PriorityMedium
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.StOnSurface
import com.joegodwin.taskflow.ui.theme.StOnSurfaceVariant
import com.joegodwin.taskflow.ui.theme.StPrimary
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHigh
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHighest
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerLow
import com.joegodwin.taskflow.ui.theme.StTextMuted
import com.joegodwin.taskflow.ui.theme.StatusError

/**
 * A ModalBottomSheet that lets the user create a task backed by the real backend:
 *   • Title (required, auto-focused)
 *   • Optional description / notes
 *   • Priority selector (Low / Medium / High)
 *
 * Saves through [QuickAddViewModel] -> [TaskRepository] -> TaskFlow Express API.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddTaskSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onTaskSaved: () -> Unit,
    viewModel: QuickAddViewModel = viewModel(
        factory = QuickAddViewModelFactory(
            RepositoryProvider.getTaskRepository(LocalContext.current)
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val titleFocusRequester = remember { FocusRequester() }

    // When the save confirms from the backend, notify caller and reset flag.
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.onSaveConsumed()
            onTaskSaved()
        }
    }

    // Auto-focus the title field when the sheet opens.
    LaunchedEffect(Unit) {
        titleFocusRequester.requestFocus()
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (!uiState.isLoading) {
                viewModel.onDismiss()
                onDismiss()
            }
        },
        sheetState = sheetState,
        containerColor = StSurfaceContainerLow,
        contentColor = StOnSurface,
        dragHandle = {
            // Stitch drag-handle pill
            Box(
                modifier = Modifier
                    .padding(top = Spacing.sm)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(StSurfaceContainerHighest)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = Spacing.md, vertical = Spacing.md)
        ) {
            // ── Header ──────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "New Task",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = StOnSurface,
                    fontSize = 18.sp
                )
                TextButton(
                    onClick = {
                        if (!uiState.isLoading) {
                            viewModel.onDismiss()
                            onDismiss()
                        }
                    },
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = "Cancel",
                        color = if (uiState.isLoading) StTextMuted.copy(alpha = 0.5f) else StTextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(Modifier.height(Spacing.md))

            // ── Title field ─────────────────────────────────────────────────
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChange,
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(titleFocusRequester),
                placeholder = {
                    Text(
                        text = "Task title…",
                        color = StTextMuted
                    )
                },
                singleLine = true,
                isError = uiState.errorMessage != null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor      = BorderActive,
                    unfocusedBorderColor    = BorderSubtle,
                    focusedTextColor        = StOnSurface,
                    unfocusedTextColor      = StOnSurface,
                    cursorColor             = StPrimary,
                    errorBorderColor        = StatusError,
                    focusedContainerColor   = StSurfaceContainerHigh,
                    unfocusedContainerColor = StSurfaceContainerHigh,
                    disabledContainerColor  = StSurfaceContainerHigh.copy(alpha = 0.5f),
                    disabledTextColor       = StOnSurface.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            // Inline validation / error message
            if (uiState.errorMessage != null) {
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    text = uiState.errorMessage!!,
                    color = StatusError,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Spacer(Modifier.height(Spacing.sm))

            // ── Description field ───────────────────────────────────────────
            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChange,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Description (optional)…",
                        color = StTextMuted
                    )
                },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { viewModel.onSave() }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor      = BorderActive,
                    unfocusedBorderColor    = BorderSubtle,
                    focusedTextColor        = StOnSurface,
                    unfocusedTextColor      = StOnSurface,
                    cursorColor             = StPrimary,
                    focusedContainerColor   = StSurfaceContainerHigh,
                    unfocusedContainerColor = StSurfaceContainerHigh,
                    disabledContainerColor  = StSurfaceContainerHigh.copy(alpha = 0.5f),
                    disabledTextColor       = StOnSurface.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(Modifier.height(Spacing.md))

            // ── Priority selector ───────────────────────────────────────────
            Text(
                text = "PRIORITY",
                style = MaterialTheme.typography.labelSmall,
                color = StTextMuted,
                letterSpacing = 0.8.sp
            )

            Spacer(Modifier.height(Spacing.xs))

            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.fillMaxWidth()
            ) {
                TaskPriority.entries.forEach { priority ->
                    PriorityChip(
                        priority    = priority,
                        isSelected  = uiState.priority == priority,
                        enabled     = !uiState.isLoading,
                        onClick     = { viewModel.onPriorityChange(priority) },
                        modifier    = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(Spacing.lg))

            // ── Save button ─────────────────────────────────────────────────
            Button(
                onClick  = viewModel::onSave,
                enabled  = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape  = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor         = StPrimary,
                    contentColor           = Color.White,
                    disabledContainerColor = StPrimary.copy(alpha = 0.6f),
                    disabledContentColor   = Color.White.copy(alpha = 0.8f)
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier    = Modifier.size(20.dp),
                        color       = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    Text(
                        text       = "Adding Task…",
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 15.sp
                    )
                } else {
                    Icon(
                        imageVector         = ImageVector.vectorResource(R.drawable.ic_nav_tasks_outline),
                        contentDescription  = null,
                        modifier            = Modifier.size(18.dp),
                        tint                = Color.White
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    Text(
                        text       = "Add Task",
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 15.sp
                    )
                }
            }

            Spacer(Modifier.height(Spacing.sm))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PriorityChip — animated pill button for priority selection
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun PriorityChip(
    priority: TaskPriority,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val priorityColor = when (priority) {
        TaskPriority.HIGH   -> PriorityHigh
        TaskPriority.MEDIUM -> PriorityMedium
        TaskPriority.LOW    -> PriorityLow
    }
    val label = when (priority) {
        TaskPriority.HIGH   -> "High"
        TaskPriority.MEDIUM -> "Medium"
        TaskPriority.LOW    -> "Low"
    }

    val bgColor by animateColorAsState(
        targetValue = if (isSelected) priorityColor.copy(alpha = 0.18f)
                      else StSurfaceContainerHighest,
        animationSpec = tween(durationMillis = 180),
        label = "priorityChipBg_$label"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) priorityColor else BorderSubtle,
        animationSpec = tween(durationMillis = 180),
        label = "priorityChipBorder_$label"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) priorityColor else StOnSurfaceVariant,
        animationSpec = tween(durationMillis = 180),
        label = "priorityChipText_$label"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (enabled) bgColor else bgColor.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = if (enabled) borderColor else borderColor.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = Spacing.sm, vertical = Spacing.xs)
    ) {
        Text(
            text       = label,
            color      = if (enabled) textColor else textColor.copy(alpha = 0.5f),
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            style      = MaterialTheme.typography.labelMedium,
            fontSize   = 13.sp
        )
    }
}
