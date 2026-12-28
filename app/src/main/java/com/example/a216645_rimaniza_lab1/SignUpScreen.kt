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
fun SignUpScreen(
    viewModel: AuthViewModel,
    onLogin: () -> Unit
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    var name by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    AuthPage(
        title = "Create Account",
        subtitle = "Start your personal wellness journey with LunaCycle."
    ) {

        // Full name
        AuthInputField(
            value = name,
            onValueChange = {
                name = it
                viewModel.clearMessages()
            },
            label = "Full Name",
            enabled = !state.isLoading
        )

        // Email
        AuthInputField(
            value = email,
            onValueChange = {
                email = it
                viewModel.clearMessages()
            },
            label = "Email",
            keyboardType = KeyboardType.Email,
            enabled = !state.isLoading
        )

        // Password
        AuthInputField(
            value = password,
            onValueChange = {
                password = it
                viewModel.clearMessages()
            },
            label = "Password",
            isPassword = true,
            enabled = !state.isLoading
        )

        Text(
            text = "Password must contain at least 8 characters.",
            color = WildBerry,
            fontSize = 12.sp
        )

        // Confirm password
        AuthInputField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                viewModel.clearMessages()
            },
            label = "Confirm Password",
            isPassword = true,
            enabled = !state.isLoading
        )

        // Loading and error messages
        AuthStatus(state)

        // Register button
        Button(
            onClick = {

                viewModel.signUp(
                    name = name,
                    email = email,
                    password = password,
                    confirmPassword = confirmPassword
                )
            },

            enabled = !state.isLoading &&
                    name.isNotBlank() &&
                    email.isNotBlank() &&
                    password.isNotEmpty() &&
                    confirmPassword.isNotEmpty(),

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
                    "Creating account..."
                else
                    "Sign Up",

                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = WildBerry.copy(alpha = 0.2f)
        )

        // Return to login page
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Already have an account?",
                fontSize = 13.sp,
                color = DarkPurple
            )

            TextButton(
                onClick = {
                    viewModel.clearMessages()
                    onLogin()
                },
                enabled = !state.isLoading
            ) {

                Text(
                    text = "Login",
                    color = WildBerry,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}