package com.example.a216645_rimaniza_lab1

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AuthNavigation(
    viewModel: AuthViewModel,
    authenticatedContent: @Composable (AuthAccount) -> Unit
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    val account = state.account

    when {

        // Checking existing login session
        state.isInitializing -> {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WildBerry),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    CircularProgressIndicator(
                        color = White
                    )

                    Text(
                        text = "Loading LunaCycle...",
                        color = White
                    )
                }
            }
        }

        // User is successfully logged in
        account != null && !state.isLoading -> {

            key(account.uid) {
                authenticatedContent(account)
            }
        }

        // User is not logged in
        else -> {

            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = "login"
            ) {

                composable("login") {

                    BackHandler(
                        enabled = state.isLoading
                    ) {
                        // Prevent navigation during login
                    }

                    LoginScreen(
                        viewModel = viewModel,

                        onSignUp = {

                            navController.navigate("signup") {
                                launchSingleTop = true
                            }
                        },

                        onForgotPassword = {

                            navController.navigate("forgot_password") {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable("signup") {

                    BackHandler {

                        if (!state.isLoading) {
                            viewModel.clearMessages()
                            navController.popBackStack()
                        }
                    }

                    SignUpScreen(
                        viewModel = viewModel,

                        onLogin = {

                            viewModel.clearMessages()
                            navController.popBackStack()
                        }
                    )
                }

                composable("forgot_password") {

                    BackHandler {

                        if (!state.isLoading) {
                            viewModel.clearMessages()
                            navController.popBackStack()
                        }
                    }

                    ForgotPasswordScreen(
                        viewModel = viewModel,

                        onBackToLogin = {

                            viewModel.clearMessages()
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}