package com.joegodwin.taskflow.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.joegodwin.taskflow.feature.auth.forgotpassword.ForgotPasswordScreen
import com.joegodwin.taskflow.feature.auth.login.LoginScreen
import com.joegodwin.taskflow.feature.auth.otp.OtpScreen
import com.joegodwin.taskflow.feature.auth.passwordupdated.PasswordUpdatedScreen
import com.joegodwin.taskflow.feature.auth.register.RegisterScreen
import com.joegodwin.taskflow.feature.auth.resetpassword.ResetPasswordScreen
import com.joegodwin.taskflow.feature.auth.splash.SplashScreen
import com.joegodwin.taskflow.feature.main.MainScreen

/**
 * Root navigation graph for the TaskFlow application.
 *
 * Structure:
 *  Root NavHost
 *  ├── auth (nested graph)
 *  │   ├── splash    — determines authenticated state
 *  │   ├── login
 *  │   ├── register
 *  │   ├── forgot_password
 *  │   ├── otp
 *  │   ├── reset_password
 *  │   └── password_updated
 *  │
 *  └── main (single composable — MainScreen owns the inner NavHost + bottom nav)
 *      MainScreen hosts: Home, Tasks, Focus, Goals, Profile tabs
 *      Secondary screens (Habits, Routines, Analytics, Reports, Notifications,
 *      Settings) will be added to the inner NavHost when implemented.
 */
@Composable
fun TaskFlowNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = AUTH_GRAPH_ROUTE
    ) {
        // ── Auth graph ─────────────────────────────────────────────────────────
        navigation(
            startDestination = Screen.Splash.route,
            route = AUTH_GRAPH_ROUTE
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(navController)
            }
            composable(Screen.Login.route) {
                LoginScreen(navController)
            }
            composable(Screen.Register.route) {
                RegisterScreen(navController)
            }
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(navController)
            }
            composable(Screen.Otp.route) {
                OtpScreen(navController)
            }
            composable(Screen.ResetPassword.route) {
                ResetPasswordScreen(navController)
            }
            composable(Screen.PasswordUpdated.route) {
                PasswordUpdatedScreen(navController)
            }
        }

        // ── Main graph — delegates to MainScreen (owns bottom nav + inner NavHost)
        navigation(
            startDestination = "main_shell",
            route = MAIN_GRAPH_ROUTE
        ) {
            composable("main_shell") {
                MainScreen(rootNavController = navController)
            }
        }
    }
}
