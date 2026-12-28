package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onBackToLogin: () -> Unit
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    var email by rememberSaveable {
        mutableStateOf("")
    }

    AuthPage(
        title = "Forgot Password?",
        subtitle = "Enter your registered email address to reset your password."
    ) {

        // Email input
        AuthInputField(
            value = email,
            onValueChange = {
                email = it
                viewModel.clearMessages()
            },
            label = "Email Address",
            keyboardType = KeyboardType.Email,
            enabled = !state.isLoading
        )

        // Loading, error and success messages
        AuthStatus(state)

        // Send password reset link
        Button(
            onClick = {

                viewModel.resetPassword(
                    email = email
                )
            },

            enabled = !state.isLoading &&
                    email.isNotBlank(),

            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),

            shape = RoundedCornerShape(25.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = WildBerry,
                contentColor = White
            )
        ) {

            Text(
                text = if (state.isLoading)
                    "Sending..."
                else
                    "Send Reset Link",

                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Check your inbox and spam folder after requesting a reset link.",
            color = WildBerry,
            fontSize = 12.sp
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = WildBerry.copy(alpha = 0.2f)
        )

        TextButton(
            onClick = {
                viewModel.clearMessages()
                onBackToLogin()
            },
            enabled = !state.isLoading,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {

            Text(
                text = "Back to Login",
                color = WildBerry,
                fontWeight = FontWeight.Bold
            )
        }
    }
}