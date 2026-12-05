package com.joegodwin.taskflow.feature.profile

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.navigation.AUTH_GRAPH_ROUTE
import com.joegodwin.taskflow.core.navigation.MAIN_GRAPH_ROUTE
import com.joegodwin.taskflow.core.ui.components.EditorialGroupHeader
import com.joegodwin.taskflow.core.ui.components.EditorialSegmentedControl
import com.joegodwin.taskflow.core.ui.components.LoadingState
import com.joegodwin.taskflow.core.ui.components.TaskFlowCard
import com.joegodwin.taskflow.core.ui.components.TaskFlowOutlineButton
import com.joegodwin.taskflow.core.ui.components.TaskFlowPrimaryButton
import com.joegodwin.taskflow.ui.theme.FrauncesFontFamily
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.TaskFlowThemePreferences
import com.joegodwin.taskflow.ui.theme.ThemeMode
import com.joegodwin.taskflow.ui.theme.paperColors
import kotlinx.coroutines.launch

/**
 * Profile Screen — Paper Editorial Refined layout.
 * Fits within a standard Android viewport without unnecessary scrolling while keeping
 * bottom-right FAB clearance and automatic scroll fallback on smaller screens.
 */
@Composable
fun ProfileScreen(
    navController: NavController,
    onNavigateToAnalytics: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            RepositoryProvider.getAuthRepository(context),
            RepositoryProvider.getTaskRepository(context),
            RepositoryProvider.getGoalRepository(context)
        )
    )

    val uiState by viewModel.uiState.collectAsState()
    var isSigningOut by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState.isLoading && uiState.user == null) {
            LoadingState(
                modifier = Modifier.fillMaxSize(),
                isFullScreen = true,
                showSkeleton = true
            )
        } else {
            // Compact screens fit cleanly without scrolling; shorter viewports or error states enable scroll.
            val needsScroll = maxHeight < 700.dp ||
                (uiState.errorMessage != null && maxHeight < 740.dp)

            val contentModifier = if (needsScroll) {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screenHorizontal)
                    .padding(top = Spacing.xs, bottom = 84.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = Spacing.screenHorizontal)
                    .padding(top = Spacing.xs, bottom = Spacing.smMd)
            }

            Column(modifier = contentModifier) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(Spacing.sm))

                // User identity block
                val displayName = uiState.user?.name?.takeIf { it.isNotBlank() } ?: "TaskFlow User"
                val initials = remember(displayName) {
                    val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                    when {
                        parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                        parts.isNotEmpty() -> parts.first().take(1).uppercase()
                        else -> "TF"
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.smMd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.paperColors.tint)
                            .border(1.dp, MaterialTheme.paperColors.line, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val emailOrGuest = buildString {
                            val email = uiState.user?.email.orEmpty()
                            if (email.isNotBlank()) append(email)
                            if (uiState.user?.isGuest == true) {
                                if (isNotEmpty()) append(" · ")
                                append("Guest session")
                            }
                        }.ifBlank { "Signed in" }

                        Text(
                            text = emailOrGuest,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.smMd))

                // Appearance section (.lst2 hairline row with Mode segmented control)
                EditorialGroupHeader(title = "Appearance")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Mode",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    EditorialSegmentedControl(
                        options = listOf(
                            ThemeMode.LIGHT to ThemeMode.LIGHT.label,
                            ThemeMode.DARK to ThemeMode.DARK.label,
                            ThemeMode.SYSTEM to ThemeMode.SYSTEM.label
                        ),
                        selected = TaskFlowThemePreferences.mode,
                        onSelect = { TaskFlowThemePreferences.mode = it }
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.paperColors.line)

                Spacer(modifier = Modifier.height(Spacing.smMd))

                // Insights / Analytics entry
                EditorialGroupHeader(title = "Insights")
                Spacer(modifier = Modifier.height(4.dp))

                TaskFlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onNavigateToAnalytics,
                    contentPadding = Spacing.smMd
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.smMd)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.paperColors.tint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.ic_dashboard),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Analytics Dashboard",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Weekly activity, categories & goals",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_chevron_right),
                            contentDescription = "Open analytics",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.smMd))

                // Progress Report PDF generator
                EditorialGroupHeader(title = "Reports & export")
                Spacer(modifier = Modifier.height(4.dp))

                TaskFlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = Spacing.smMd
                ) {
                    Text(
                        text = "Progress Report",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Generate a PDF summarizing your completed tasks and active goals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(Spacing.sm))

                    TaskFlowPrimaryButton(
                        text = "Generate PDF Report",
                        isLoading = uiState.isGeneratingPdf,
                        onClick = {
                            viewModel.generateProgressReport(context) { uri ->
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(
                                    Intent.createChooser(intent, "Share Progress Report")
                                )
                            }
                        }
                    )

                    if (uiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(Spacing.xs))
                        Text(
                            text = uiState.errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.smMd))

                // Account & About unboxed hairline rows
                EditorialGroupHeader(title = "Account")
                Spacer(modifier = Modifier.height(2.dp))

                ProfileEditorialRow(
                    icon = Icons.Default.Person,
                    title = "Account Type",
                    subtitle = if (uiState.user?.isGuest == true) "Guest Session" else "TaskFlow Account"
                )
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.paperColors.line)
                ProfileEditorialRow(
                    icon = Icons.Default.Info,
                    title = "TaskFlow Version",
                    subtitle = "1.0.0"
                )
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.paperColors.line)

                Spacer(modifier = Modifier.height(Spacing.smMd))

                // Leave right-side clearance for MainScreen's Quick-Add FAB when non-scrolling
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = if (needsScroll) 0.dp else 68.dp)
                ) {
                    TaskFlowOutlineButton(
                        text = if (isSigningOut) "Signing out..." else "Sign out",
                        enabled = !isSigningOut,
                        isDestructive = true,
                        onClick = {
                            isSigningOut = true
                            coroutineScope.launch {
                                RepositoryProvider.getAuthRepository(context).logout()
                                RepositoryProvider.clearAllCaches(context)
                                navController.navigate(AUTH_GRAPH_ROUTE) {
                                    popUpTo(MAIN_GRAPH_ROUTE) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileEditorialRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(Spacing.smMd))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
