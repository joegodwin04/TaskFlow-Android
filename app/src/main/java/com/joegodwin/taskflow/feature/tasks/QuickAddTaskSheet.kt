package com.joegodwin.taskflow.feature.tasks

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.ui.components.EditorialPillChip
import com.joegodwin.taskflow.core.ui.components.TaskFlowOutlineButton
import com.joegodwin.taskflow.core.ui.components.TaskFlowPrimaryButton
import com.joegodwin.taskflow.core.ui.components.TaskFlowTextField
import com.joegodwin.taskflow.domain.model.TaskPriority
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.paperColors

/**
 * Paper Editorial ModalBottomSheet for creating a task backed by [QuickAddViewModel].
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

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.onSaveConsumed()
            onTaskSaved()
        }
    }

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
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.paperColors.line)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.smMd)
        ) {
            Text(
                text = "New task",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(Spacing.md))

            TaskFlowTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChange,
                label = "Task",
                placeholder = "What needs doing?",
                isError = uiState.errorMessage != null,
                errorMessage = uiState.errorMessage,
                enabled = !uiState.isLoading,
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.focusRequester(titleFocusRequester),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(Modifier.height(Spacing.smMd))

            TaskFlowTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChange,
                label = "Notes (optional)",
                placeholder = "Add details…",
                enabled = !uiState.isLoading,
                singleLine = false,
                maxLines = 4,
                containerColor = MaterialTheme.colorScheme.background,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { viewModel.onSave() }
                )
            )

            Spacer(Modifier.height(Spacing.md))

            Text(
                text = "Priority",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.fillMaxWidth()
            ) {
                val ordered = listOf(TaskPriority.LOW, TaskPriority.MEDIUM, TaskPriority.HIGH)
                ordered.forEach { priority ->
                    val label = when (priority) {
                        TaskPriority.LOW -> "Low"
                        TaskPriority.MEDIUM -> "Medium"
                        TaskPriority.HIGH -> "High"
                    }
                    EditorialPillChip(
                        text = label,
                        selected = uiState.priority == priority,
                        useAccentWhenSelected = true,
                        onClick = {
                            if (!uiState.isLoading) viewModel.onPriorityChange(priority)
                        }
                    )
                }
            }

            Spacer(Modifier.height(Spacing.lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TaskFlowOutlineButton(
                    text = "Cancel",
                    onClick = {
                        if (!uiState.isLoading) {
                            viewModel.onDismiss()
                            onDismiss()
                        }
                    },
                    enabled = !uiState.isLoading,
                    fillWidth = false
                )
                TaskFlowPrimaryButton(
                    text = if (uiState.isLoading) "Adding…" else "Add task",
                    onClick = viewModel::onSave,
                    enabled = !uiState.isLoading,
                    isLoading = uiState.isLoading,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(Spacing.sm))
        }
    }
}
