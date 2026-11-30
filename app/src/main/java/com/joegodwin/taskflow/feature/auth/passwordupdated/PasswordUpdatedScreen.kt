package com.joegodwin.taskflow.feature.auth.passwordupdated

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController

/** Confirmation screen shown after a successful password reset. No ViewModel needed. */
@Composable
fun PasswordUpdatedScreen(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Password Updated Screen")
    }
}
