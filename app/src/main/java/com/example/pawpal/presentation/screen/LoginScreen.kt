package com.example.pawpal.presentation.screen

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String) -> Unit
) {
    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var isRegistration by rememberSaveable {
        mutableStateOf(false)
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var submitted by rememberSaveable {
        mutableStateOf(false)
    }

    val emailValid = Patterns.EMAIL_ADDRESS
        .matcher(email.trim()).matches()

    val passwordValid = if (isRegistration) {
        password.length >= 6
    } else {
        password.isNotBlank()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {

            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Spacer(Modifier.height(24.dp))

                Surface(
                    modifier = Modifier.size(88.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme
                        .colorScheme.primaryContainer
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme
                                .colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "PawPal",
                    style = MaterialTheme
                        .typography.headlineLarge,
                    color = MaterialTheme
                        .colorScheme.primary
                )

                Text(
                    text = "Care starts here.",
                    style = MaterialTheme
                        .typography.bodyMedium,
                    color = MaterialTheme
                        .colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(32.dp))

                Text(
                    text = if (isRegistration)
                        "Create account"
                    else
                        "Welcome back!",
                    style = MaterialTheme
                        .typography.headlineMedium,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (isRegistration)
                        "Start your pet care journey."
                    else
                        "Sign in to care for your furry friends.",
                    style = MaterialTheme
                        .typography.bodyMedium,
                    color = MaterialTheme
                        .colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email address") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null
                        )
                    },
                    isError = submitted && !emailValid,
                    supportingText = {
                        if (submitted && !emailValid) {
                            Text("Enter a valid email address")
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    singleLine = true,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible =
                                    !passwordVisible
                            }
                        ) {
                            Icon(
                                imageVector =
                                    if (passwordVisible)
                                        Icons.Default.VisibilityOff
                                    else
                                        Icons.Default.Visibility,
                                contentDescription =
                                    if (passwordVisible)
                                        "Hide password"
                                    else
                                        "Show password"
                            )
                        }
                    },
                    visualTransformation =
                        if (passwordVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    isError = submitted && !passwordValid,
                    supportingText = {
                        if (submitted && !passwordValid) {
                            Text(
                                if (isRegistration)
                                    "Use at least 6 characters"
                                else
                                    "Enter your password"
                            )
                        } else if (isRegistration) {
                            Text("At least 6 characters")
                        }
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {

                    Spacer(Modifier.height(12.dp))

                    Surface(
                        color = MaterialTheme
                            .colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme
                                .colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    enabled = !isLoading,
                    onClick = {
                        submitted = true

                        if (emailValid && passwordValid) {
                            if (isRegistration) {
                                onSignUp(
                                    email.trim(),
                                    password
                                )
                            } else {
                                onSignIn(
                                    email.trim(),
                                    password
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {

                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme
                                .colorScheme.primary
                        )
                    } else {
                        Text(
                            text = if (isRegistration)
                                "Create account"
                            else
                                "Sign in",
                            style = MaterialTheme
                                .typography.titleMedium
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = if (isRegistration)
                        "Already have an account?"
                    else
                        "New to PawPal?",
                    style = MaterialTheme
                        .typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        isRegistration = !isRegistration
                        submitted = false
                        password = ""
                        passwordVisible = false
                    }
                ) {
                    Text(
                        if (isRegistration)
                            "Sign in"
                        else
                            "Create an account"
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
