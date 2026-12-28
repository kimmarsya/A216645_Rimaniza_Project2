package com.example.a216645_rimaniza_lab1

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onSignUp: () -> Unit,
    onForgotPassword: () -> Unit
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    AuthPage(
        title = "Welcome Back",
        subtitle = "Sign in to continue your wellness journey."
    ) {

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

        TextButton(
            onClick = {
                viewModel.clearMessages()
                onForgotPassword()
            },
            enabled = !state.isLoading,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                text = "Forgot Password?",
                color = WildBerry
            )
        }

        AuthStatus(state)

        Button(
            onClick = {
                viewModel.login(
                    email = email,
                    password = password
                )
            },
            enabled = !state.isLoading &&
                    email.isNotBlank() &&
                    password.isNotEmpty(),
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
                    "Signing in..."
                else
                    "Login",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = WildBerry.copy(alpha = 0.2f)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Don't have an account?",
                fontSize = 13.sp,
                color = DarkPurple
            )

            TextButton(
                onClick = {
                    viewModel.clearMessages()
                    onSignUp()
                },
                enabled = !state.isLoading
            ) {
                Text(
                    text = "Sign Up",
                    color = WildBerry,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Reusable authentication page layout
@Composable
fun AuthPage(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WildBerry)
            .safeDrawingPadding()
            .imePadding()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Spacer(Modifier.height(16.dp))

            Image(
                painter = painterResource(id = R.drawable.corgi),
                contentDescription = "LunaCycle illustration",
                modifier = Modifier.size(110.dp)
            )

            Text(
                text = "LunaCycle",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = LightPurple
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = title,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPurple
                    )

                    Text(
                        text = subtitle,
                        fontSize = 14.sp,
                        color = WildBerry
                    )

                    Spacer(Modifier.height(4.dp))

                    content()
                }
            }

            Text(
                text = "SDG 3 • Good Health and Well-being",
                color = GreyText,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

// Reusable input field
@Composable
fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    enabled: Boolean = true
) {

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword)
                KeyboardType.Password
            else
                keyboardType,
            autoCorrectEnabled = false
        ),
        visualTransformation =
            if (isPassword && !passwordVisible)
                PasswordVisualTransformation()
            else
                VisualTransformation.None,
        trailingIcon = {

            if (isPassword) {

                TextButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    },
                    enabled = enabled
                ) {
                    Text(
                        text = if (passwordVisible)
                            "Hide"
                        else
                            "Show",
                        fontSize = 12.sp,
                        color = WildBerry
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = WildBerry,
            unfocusedBorderColor = CardBerry,
            focusedLabelColor = WildBerry,
            unfocusedLabelColor = WildBerry,
            focusedTextColor = DarkPurple,
            unfocusedTextColor = DarkPurple,
            cursorColor = WildBerry,
            focusedContainerColor = White,
            unfocusedContainerColor = White
        )
    )
}

// Reusable loading and status messages
@Composable
fun AuthStatus(
    state: AuthUiState
) {

    if (state.isLoading) {

        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = WildBerry,
            trackColor = Pink.copy(alpha = 0.3f)
        )
    }

    state.error?.let { error ->

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(12.dp)
        ) {

            Text(
                text = error,
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontSize = 13.sp,
                modifier = Modifier.padding(12.dp)
            )
        }
    }

    state.message?.let { message ->

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Pink.copy(alpha = 0.3f),
            shape = RoundedCornerShape(12.dp)
        ) {

            Text(
                text = message,
                color = DarkPurple,
                fontSize = 13.sp,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}