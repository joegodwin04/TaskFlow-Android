package com.joegodwin.taskflow.feature.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.navigation.NavController
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.auth.DataStoreTokenStorage
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.core.di.RepositoryProvider
import com.joegodwin.taskflow.core.navigation.AUTH_GRAPH_ROUTE
import com.joegodwin.taskflow.core.navigation.MAIN_GRAPH_ROUTE
import com.joegodwin.taskflow.core.network.RetrofitClient
import com.joegodwin.taskflow.data.repository.AuthRepositoryImpl
import com.joegodwin.taskflow.domain.model.User
import com.joegodwin.taskflow.ui.theme.Spacing
import com.joegodwin.taskflow.ui.theme.StOnSurface
import com.joegodwin.taskflow.ui.theme.StOnSurfaceVariant
import com.joegodwin.taskflow.ui.theme.StOutlineVariant
import com.joegodwin.taskflow.ui.theme.StPrimary
import com.joegodwin.taskflow.ui.theme.StSurface
import com.joegodwin.taskflow.ui.theme.StSurfaceContainer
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
    val tokenStorage = remember { DataStoreTokenStorage(context) }
    val authRepository = remember { AuthRepositoryImpl(RetrofitClient.createApi(), tokenStorage) }

    var user by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSigningOut by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        when (val result = authRepository.getCurrentUser()) {
            is Resource.Success -> {
                user = result.data
                isLoading = false
            }
            else -> {
                isLoading = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StSurface)
            .padding(Spacing.md),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = StPrimary)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 40.dp, bottom = Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                val initials = remember(user?.name) {
                    val parts = user?.name?.trim()?.split(Regex("\\s+"))?.filter { it.isNotEmpty() }.orEmpty()
                    when {
                        parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
                        parts.size == 1 -> parts[0].take(2).uppercase()
                        else -> "TF"
                    }
                }

                // Avatar circle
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
                    text = user?.name ?: "TaskFlow User",
                    style = MaterialTheme.typography.titleLarge,
                    color = StOnSurface,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(Spacing.xs))

                Text(
                    text = user?.email ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StOnSurfaceVariant
                )

                Spacer(Modifier.height(Spacing.xl))

                // ── Analytics entry card ─────────────────────────────────────
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigateToAnalytics() },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh),
                    border = BorderStroke(1.dp, StOutlineVariant.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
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
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Analytics",
                                style = MaterialTheme.typography.titleMedium,
                                color = StOnSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Weekly activity, categories & goal progress",
                                style = MaterialTheme.typography.bodySmall,
                                color = StOnSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_chevron_right),
                            contentDescription = "Open Analytics",
                            tint = StOnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(Spacing.md))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = StSurfaceContainerHigh)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md)
                    ) {
                        Text(
                            text = "Account Session",
                            style = MaterialTheme.typography.titleMedium,
                            color = StOnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            text = "Authenticated with TaskFlow backend",
                            style = MaterialTheme.typography.bodySmall,
                            color = StOnSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(Spacing.xl))

                Button(
                    onClick = {
                        isSigningOut = true
                        coroutineScope.launch {
                            authRepository.logout()
                            RepositoryProvider.clearAllCaches(context)
                            navController.navigate(AUTH_GRAPH_ROUTE) {
                                popUpTo(MAIN_GRAPH_ROUTE) { inclusive = true }
                            }
                        }
                    },
                    enabled = !isSigningOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusError,
                        contentColor = StOnSurface
                    )
                ) {
                    if (isSigningOut) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = StOnSurface,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Sign Out",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
