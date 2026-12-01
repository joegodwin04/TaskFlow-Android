package com.joegodwin.taskflow.feature.profile

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.navigation.AUTH_GRAPH_ROUTE
import com.joegodwin.taskflow.core.navigation.MAIN_GRAPH_ROUTE
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.StOnSurface
import com.joegodwin.taskflow.ui.theme.StOnSurfaceVariant
import com.joegodwin.taskflow.ui.theme.StPrimary
import com.joegodwin.taskflow.ui.theme.StSurface
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerHigh
import com.joegodwin.taskflow.ui.theme.StatusError
import kotlinx.coroutines.launch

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = Spacing.xl)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StSurfaceContainerHigh.copy(alpha = 0.92f))
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    color = StOnSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = StPrimary)
                }
            } else {
                // A. Profile Header
                Column(
                    modifier = Modifier.fillMaxWidth().padding(Spacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val initials = remember(uiState.user?.name) {
                        val parts = uiState.user?.name?.trim()?.split(Regex("\\s+"))?.filter { it.isNotEmpty() }.orEmpty()
                        when {
                            parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
                            parts.size == 1 -> parts[0].take(2).uppercase()
                            else -> "TF"
                        }
                    }

                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        color = StPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.headlineMedium,
                                color = StOnSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(Spacing.md))
                    Text(
                        text = uiState.user?.name ?: "TaskFlow User",
                        style = MaterialTheme.typography.titleLarge,
                        color = StOnSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = uiState.user?.email ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StOnSurfaceVariant
                    )
                }

                Spacer(Modifier.height(Spacing.md))

                // Analytics Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.md)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigateToAnalytics() },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StPrimary.copy(alpha = 0.16f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = ImageVector.vectorResource(R.drawable.ic_dashboard),
                                    contentDescription = null,
                                    tint = StPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(Spacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Analytics Dashboard", style = MaterialTheme.typography.titleMedium, color = StOnSurface)
                            Text("View weekly activity & metrics", style = MaterialTheme.typography.bodySmall, color = StOnSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = StOnSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(Modifier.height(Spacing.lg))

                // B. Account & Security
                Text(
                    text = "Account & Security",
                    style = MaterialTheme.typography.labelMedium,
                    color = StPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)
                )
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh)
                ) {
                    Column {
                        ProfileRowItem(icon = Icons.Default.Person, title = "Account Type", subtitle = if (uiState.user?.isGuest == true) "Guest Session" else "TaskFlow Account")
                        HorizontalDivider(color = StSurface)
                        ProfileRowItem(icon = Icons.Default.Lock, title = "Security", subtitle = "Password management via web app only")
                    }
                }

                Spacer(Modifier.height(Spacing.lg))

                // C. Progress Report
                Text(
                    text = "Progress Report",
                    style = MaterialTheme.typography.labelMedium,
                    color = StPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)
                )
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh)
                ) {
                    Column(modifier = Modifier.padding(Spacing.md)) {
                        Text("Export your progress", style = MaterialTheme.typography.titleMedium, color = StOnSurface)
                        Spacer(Modifier.height(Spacing.xs))
                        Text("Generate a PDF summarizing your completed tasks and active goals.", style = MaterialTheme.typography.bodySmall, color = StOnSurfaceVariant)
                        Spacer(Modifier.height(Spacing.md))
                        
                        Button(
                            onClick = {
                                viewModel.generateProgressReport(context) { uri ->
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Progress Report"))
                                }
                            },
                            enabled = !uiState.isGeneratingPdf,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = StPrimary)
                        ) {
                            if (uiState.isGeneratingPdf) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = StOnSurface, strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Generating...")
                            } else {
                                Text("Generate PDF Report")
                            }
                        }

                        if (uiState.errorMessage != null) {
                            Spacer(Modifier.height(Spacing.sm))
                            Text(
                                text = uiState.errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError
                            )
                        }
                    }
                }

                Spacer(Modifier.height(Spacing.lg))

                // D. About
                Text(
                    text = "About",
                    style = MaterialTheme.typography.labelMedium,
                    color = StPrimary,
                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)
                )
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh)
                ) {
                    ProfileRowItem(icon = Icons.Default.Info, title = "TaskFlow Version", subtitle = "1.0.0")
                }

                Spacer(Modifier.height(Spacing.xl))

                // Sign Out
                Button(
                    onClick = {
                        isSigningOut = true
                        coroutineScope.launch {
                            RepositoryProvider.getAuthRepository(context).logout()
                            RepositoryProvider.clearAllCaches(context)
                            navController.navigate(AUTH_GRAPH_ROUTE) {
                                popUpTo(MAIN_GRAPH_ROUTE) { inclusive = true }
                            }
                        }
                    },
                    enabled = !isSigningOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.md)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusError,
                        contentColor = StOnSurface
                    )
                ) {
                    if (isSigningOut) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = StOnSurface, strokeWidth = 2.dp)
                    } else {
                        Text(text = "Sign Out", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileRowItem(icon: ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(Spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = StOnSurfaceVariant, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(Spacing.md))
        Column {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = StOnSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = StOnSurfaceVariant)
        }
    }
}