package com.joegodwin.taskflow.core.navigation

/**
 * Single source of truth for every navigation route in the application.
 *
 * Using a sealed class with a [route] string keeps routes type-safe at the
 * definition site and avoids magic strings scattered across the codebase.
 *
 * Graph-level routes ("auth", "main") are defined as top-level constants so
 * the NavHost can reference them when setting up nested navigation.
 */
sealed class Screen(val route: String) {

    // ── Auth flow ─────────────────────────────────────────────────────────────
    data object Splash          : Screen("splash")
    data object Login           : Screen("login")
    data object Register        : Screen("register")
    data object ForgotPassword  : Screen("forgot_password")
    data object Otp             : Screen("otp")
    data object ResetPassword   : Screen("reset_password")
    data object PasswordUpdated : Screen("password_updated")

    // ── Main / bottom-nav flow ────────────────────────────────────────────────
    data object Home            : Screen("home")
    data object Tasks           : Screen("tasks")
    data object Focus           : Screen("focus")
    data object Goals           : Screen("goals")
    data object Profile         : Screen("profile")

    // ── Secondary screens (reachable from menus / deep links) ─────────────────
    data object Habits          : Screen("habits")
    data object Routines        : Screen("routines")
    data object Analytics       : Screen("analytics")
    data object Reports         : Screen("reports")
    data object Notifications   : Screen("notifications")
    data object Settings        : Screen("settings")
}

/** Top-level route for the authentication nested graph. */
const val AUTH_GRAPH_ROUTE = "auth"

/** Top-level route for the main-app nested graph. */
const val MAIN_GRAPH_ROUTE = "main"
