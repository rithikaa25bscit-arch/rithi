package com.flasha.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.ui.components.FlashaBrandBadge
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaPasswordField
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.components.FlashaStatusBanner
import com.flasha.app.ui.components.FlashaTextField
import com.flasha.app.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    authViewModel: AuthViewModel,
    initialEmail: String = "",
    onNavigateBackToLogin: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()

    var email by rememberSaveable(initialEmail) { mutableStateOf(initialEmail) }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text("Reset password", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBackToLogin) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to sign in"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FlashaGradients.screenBackground())
                .padding(innerPadding)
        ) {
            FlashaResponsiveContainer(
                maxWidth = 480.dp,
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 12 }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FlashaBrandBadge(size = 60.dp, animate = false)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Forgot your password?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Verify your email and set a new securely hashed password.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        FlashaGlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                FlashaStatusBanner(
                                    message = localError ?: uiState.errorMessage,
                                    isError = true
                                )
                                FlashaStatusBanner(
                                    message = uiState.infoMessage,
                                    isError = false
                                )

                                FlashaTextField(
                                    value = email,
                                    onValueChange = {
                                        email = it
                                        localError = null
                                        authViewModel.clearMessages()
                                    },
                                    label = "Email address",
                                    placeholder = "you@example.com",
                                    leadingIcon = Icons.Rounded.Email,
                                    keyboardType = KeyboardType.Email
                                )

                                FlashaPasswordField(
                                    value = newPassword,
                                    onValueChange = {
                                        newPassword = it
                                        localError = null
                                        authViewModel.clearMessages()
                                    },
                                    label = "New password",
                                    passwordVisible = passwordVisible,
                                    onToggleVisibility = { passwordVisible = !passwordVisible }
                                )

                                FlashaPasswordField(
                                    value = confirmPassword,
                                    onValueChange = {
                                        confirmPassword = it
                                        localError = null
                                        authViewModel.clearMessages()
                                    },
                                    label = "Confirm new password",
                                    passwordVisible = passwordVisible,
                                    onToggleVisibility = { passwordVisible = !passwordVisible }
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                FlashaGradientButton(
                                    text = "Update password",
                                    onClick = {
                                        if (newPassword != confirmPassword) {
                                            localError = "Passwords do not match."
                                        } else {
                                            localError = null
                                            authViewModel.resetPassword(email, newPassword)
                                        }
                                    },
                                    isLoading = uiState.isLoading,
                                    leadingIcon = Icons.Rounded.LockReset
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Remembered your password?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = onNavigateBackToLogin) {
                                Text("Sign in", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
