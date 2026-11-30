package com.joegodwin.taskflow.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.joegodwin.taskflow.ui.theme.PrimaryPurple
import com.joegodwin.taskflow.ui.theme.TextInverse
import com.joegodwin.taskflow.ui.theme.BorderDefault

// ─────────────────────────────────────────────────────────────────────────────
// TaskFlow Buttons
// Two variants used across all feature screens:
//   TaskFlowPrimaryButton  — filled purple, main CTAs
//   TaskFlowOutlineButton  — bordered, secondary/cancel actions
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Primary full-width action button.
 *
 * Usage: "Login", "Save Task", "Start Focus", "Create Goal"
 */
@Composable
fun TaskFlowPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    Button(
        onClick  = onClick,
        enabled  = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape  = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor         = PrimaryPurple,
            contentColor           = TextInverse,
            disabledContainerColor = PrimaryPurple.copy(alpha = 0.38f),
            disabledContentColor   = TextInverse.copy(alpha = 0.38f),
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation  = 0.dp,
            pressedElevation  = 0.dp,
            focusedElevation  = 0.dp,
            hoveredElevation  = 2.dp,
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color       = TextInverse,
                strokeWidth = 2.dp,
                modifier    = Modifier.height(20.dp)
            )
        } else {
            Text(
                text  = text,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/**
 * Secondary outlined button — used for less prominent actions.
 *
 * Usage: "Register instead", "Cancel", "Skip"
 */
@Composable
fun TaskFlowOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.primary,
) {
    OutlinedButton(
        onClick  = onClick,
        enabled  = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape  = MaterialTheme.shapes.large,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor         = contentColor,
            disabledContentColor = contentColor.copy(alpha = 0.38f),
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            width = 1.dp,
        ),
    ) {
        Text(
            text  = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
