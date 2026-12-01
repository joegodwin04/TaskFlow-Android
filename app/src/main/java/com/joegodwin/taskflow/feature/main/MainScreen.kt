package com.joegodwin.taskflow.feature.main

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.joegodwin.taskflow.R
import com.joegodwin.taskflow.core.navigation.Screen
import com.joegodwin.taskflow.feature.analytics.AnalyticsScreen
import com.joegodwin.taskflow.feature.focus.FocusScreen
import com.joegodwin.taskflow.feature.focus.FocusViewModel
import com.joegodwin.taskflow.feature.goals.GoalsScreen
import com.joegodwin.taskflow.feature.home.HomeScreen
import com.joegodwin.taskflow.feature.notifications.NotificationsScreen
import com.joegodwin.taskflow.feature.profile.ProfileScreen
import com.joegodwin.taskflow.feature.reports.ReportsScreen
import com.joegodwin.taskflow.feature.tasks.QuickAddTaskSheet
import com.joegodwin.taskflow.feature.tasks.TasksScreen
import com.joegodwin.taskflow.ui.theme.BorderSubtle
import com.joegodwin.taskflow.ui.theme.StOnSurface
import com.joegodwin.taskflow.ui.theme.StPrimary
import com.joegodwin.taskflow.ui.theme.StSurface
import com.joegodwin.taskflow.ui.theme.StSurfaceContainerLow
import com.joegodwin.taskflow.ui.theme.StTextMuted
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────────────────
// TaskFlow Bottom Navigation Items — Stitch-approved 4-tab layout
//
// Stitch design: Home | Tasks | Goals | Profile
// Focus is accessible from the Deep Work banner on the Home screen and from
// the Focus route registered in the inner NavHost (reachable via deep links /
// future entry points). The FocusScreen and FocusViewModel are NOT removed.
// ─────────────────────────────────────────────────────────────────────────────

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val unselectedIconRes: Int,
    val selectedIconRes: Int,
)

private val bottomNavItems = listOf(
    BottomNavItem(
        screen = Screen.Home,
        label = "Home",
        unselectedIconRes = R.drawable.ic_nav_home_outline,
        selectedIconRes   = R.drawable.ic_nav_home_filled,
    ),
    BottomNavItem(
        screen = Screen.Tasks,
        label = "Tasks",
        unselectedIconRes = R.drawable.ic_nav_tasks_outline,
        selectedIconRes   = R.drawable.ic_nav_tasks_filled,
    ),
    BottomNavItem(
        screen = Screen.Goals,
        label = "Goals",
        unselectedIconRes = R.drawable.ic_nav_goals_outline,
        selectedIconRes   = R.drawable.ic_nav_goals_filled,
    ),
    BottomNavItem(
        screen = Screen.Profile,
        label = "Profile",
        unselectedIconRes = R.drawable.ic_nav_profile_outline,
        selectedIconRes   = R.drawable.ic_nav_profile_filled,
    ),
)

// ─────────────────────────────────────────────────────────────────────────────
// MainScreen — Authenticated app shell
//
// Hosts the 4-tab bottom nav (Stitch-approved), a FAB for quick task creation,
// and the inner NavHost. The Focus route is still registered in the NavHost so
// it can be navigated to programmatically (e.g., from the Home banner).
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(rootNavController: NavController) {
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Shared FocusViewModel scoped to MainScreen so timer state survives tab switches
    val focusViewModel: FocusViewModel = viewModel()
    val focusUiState by focusViewModel.uiState.collectAsState()

    // ── Quick-add sheet state ────────────────────────────────────────────────
    var showQuickAddSheet by remember { mutableStateOf(false) }
    val quickAddSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState  = remember { SnackbarHostState() }
    val coroutineScope     = rememberCoroutineScope()

    val currentRoute = currentDestination?.route
    val showQuickAddFab = currentRoute != Screen.Focus.route &&
        currentRoute != Screen.Analytics.route &&
        currentRoute != Screen.Notifications.route

    Scaffold(
        containerColor = StSurface,
        snackbarHost   = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (showQuickAddFab) {
                // Quick-add FAB — Stitch spec: full-circle, 56 dp, primary cobalt fill with add (+) icon
                FloatingActionButton(
                    onClick = { showQuickAddSheet = true },
                    shape = CircleShape,
                    containerColor = StPrimary,
                    contentColor = StOnSurface,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_add),
                        contentDescription = "Quick add task",
                        modifier = Modifier.size(28.dp),
                        tint = StOnSurface
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = {
            TaskFlowBottomBar(
                navController = bottomNavController,
                currentDestination = currentDestination
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    navController = rootNavController,
                    isFocusTimerRunning = focusUiState.isTimerRunning,
                    focusTimerDisplay = if (focusUiState.hasStarted) focusUiState.formattedTime else null,
                    onStartFocusSession = {
                        bottomNavController.navigate(Screen.Focus.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToTasks = {
                        bottomNavController.navigate(Screen.Tasks.route) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToProfile = {
                        bottomNavController.navigate(Screen.Profile.route) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToNotifications = {
                        bottomNavController.navigate(Screen.Notifications.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Screen.Tasks.route) {
                TasksScreen(navController = rootNavController)
            }
            composable(Screen.Goals.route) {
                GoalsScreen(navController = rootNavController)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    navController = rootNavController,
                    onNavigateToAnalytics = {
                        bottomNavController.navigate(Screen.Analytics.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            // Focus: reachable from Home Deep Work / Focus Timer card
            composable(Screen.Focus.route) {
                FocusScreen(
                    onNavigateBack = { bottomNavController.popBackStack() },
                    viewModel = focusViewModel
                )
            }
            // Analytics: reachable from Profile screen
            composable(Screen.Analytics.route) {
                AnalyticsScreen(
                    onNavigateBack = { bottomNavController.popBackStack() }
                )
            }
            // Notifications: reachable from Home top-bar bell icon
            composable(Screen.Notifications.route) {
                NotificationsScreen(
                    onNavigateBack = { bottomNavController.popBackStack() }
                )
            }
            // Reports: registered in inner NavHost, reachable via Screen.Reports route
            composable(Screen.Reports.route) {
                ReportsScreen(navController = rootNavController)
            }
        }
    }

    // ── Quick-add bottom sheet ───────────────────────────────────────────────
    // Rendered outside Scaffold so it overlays the bottom bar correctly.
    if (showQuickAddSheet) {
        QuickAddTaskSheet(
            sheetState  = quickAddSheetState,
            onDismiss   = { showQuickAddSheet = false },
            onTaskSaved = {
                showQuickAddSheet = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Task added!")
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// TaskFlowBottomBar — 4-tab Stitch design
//
// Selected:   filled icon + StPrimary (cobalt) tint + active indicator pill
// Unselected: outlined icon + StTextMuted tint
// Container:  StSurfaceContainerLow with a 1 dp hairline separator above
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun TaskFlowBottomBar(
    navController: NavController,
    currentDestination: androidx.navigation.NavDestination?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = BorderSubtle
        )

        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            containerColor = StSurfaceContainerLow,
            tonalElevation = 0.dp
        ) {
            bottomNavItems.forEach { item ->
                val isSelected = currentDestination?.hierarchy?.any { navDest ->
                    navDest.route == item.screen.route || 
                    (item.screen == Screen.Profile && navDest.route == Screen.Analytics.route)
                } == true

                val iconSize by animateDpAsState(
                    targetValue = if (isSelected) 26.dp else 24.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "iconSize_${item.label}"
                )

                NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                        if (currentDestination?.route == Screen.Analytics.route && item.screen == Screen.Profile) {
                            navController.popBackStack(Screen.Profile.route, inclusive = false)
                        } else {
                            navController.navigate(item.screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = ImageVector.vectorResource(
                                    id = if (isSelected) item.selectedIconRes
                                    else item.unselectedIconRes
                                ),
                                contentDescription = item.label,
                                modifier = Modifier.size(iconSize),
                                tint = if (isSelected) StPrimary else StTextMuted
                            )
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) StPrimary else StTextMuted
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor   = StPrimary,
                        unselectedIconColor = StTextMuted,
                        selectedTextColor   = StPrimary,
                        unselectedTextColor = StTextMuted,
                        indicatorColor      = StPrimary.copy(alpha = 0.12f)
                    ),
                    alwaysShowLabel = true
                )
            }
        }
    }
}


