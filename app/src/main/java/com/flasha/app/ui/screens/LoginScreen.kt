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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.ui.components.FlashaBrandBadge
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaHeroBanner
import com.flasha.app.ui.components.FlashaPasswordField
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.components.FlashaStatusBanner
import com.flasha.app.ui.components.FlashaTextField
import com.flasha.app.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    savedEmail: String,
    onNavigateToRegister: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()

    var email by rememberSaveable(savedEmail) { mutableStateOf(savedEmail) }
    var password by rememberSaveable { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FlashaGradients.screenBackground())
                .padding(innerPadding)
        ) {
            FlashaResponsiveContainer(
                maxWidth = 480.dp,
                contentAlignment = Alignment.Center
            ) { isWideScreen ->
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 12 }
                ) {
                    if (isWideScreen) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp, vertical = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BrandShowcasePanel(modifier = Modifier.weight(1f))
                            LoginFormSection(
                                modifier = Modifier.weight(1f),
                                email = email,
                                password = password,
                                rememberMe = rememberMe,
                                passwordVisible = passwordVisible,
                                isLoading = uiState.isLoading,
                                errorMessage = uiState.errorMessage,
                                infoMessage = uiState.infoMessage,
                                onEmailChange = {
                                    email = it
                                    authViewModel.clearMessages()
                                },
                                onPasswordChange = {
                                    password = it
                                    authViewModel.clearMessages()
                                },
                                onRememberMeChange = { rememberMe = it },
                                onTogglePassword = { passwordVisible = !passwordVisible },
                                onForgotPassword = { showResetDialog = true },
                                onSubmit = { authViewModel.login(email, password, rememberMe) },
                                onNavigateToRegister = onNavigateToRegister
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 22.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            FlashaBrandBadge(size = 70.dp)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "FLASHA",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Fast, focused, beautifully organized",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            LoginFormSection(
                                email = email,
                                password = password,
                                rememberMe = rememberMe,
                                passwordVisible = passwordVisible,
                                isLoading = uiState.isLoading,
                                errorMessage = uiState.errorMessage,
                                infoMessage = uiState.infoMessage,
                                onEmailChange = {
                                    email = it
                                    authViewModel.clearMessages()
                                },
                                onPasswordChange = {
                                    password = it
                                    authViewModel.clearMessages()
                                },
                                onRememberMeChange = { rememberMe = it },
                                onTogglePassword = { passwordVisible = !passwordVisible },
                                onForgotPassword = { showResetDialog = true },
                                onSubmit = { authViewModel.login(email, password, rememberMe) },
                                onNavigateToRegister = onNavigateToRegister
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        ResetPasswordDialog(
            initialEmail = email,
            onDismiss = { showResetDialog = false },
            onSubmit = { targetEmail, newPassword ->
                authViewModel.resetPassword(targetEmail, newPassword)
                showResetDialog = false
            }
        )
    }
}

@Composable
private fun BrandShowcasePanel(modifier: Modifier = Modifier) {
    FlashaHeroBanner(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            FlashaBrandBadge(size = 64.dp)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Welcome to FLASHA",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Text(
                    text = "Your streamlined workspace with offline-first Room storage and instant access.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureRow(Icons.Rounded.Speed, "Instant offline-first speed")
                FeatureRow(Icons.Rounded.Shield, "Salted local authentication")
                FeatureRow(Icons.Rounded.AutoAwesome, "Adaptive light & dark themes")
            }
        }
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.92f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.92f)
        )
    }
}

@Composable
private fun LoginFormSection(
    email: String,
    password: String,
    rememberMe: Boolean,
    passwordVisible: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onTogglePassword: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FlashaGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Sign in",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Enter your credentials to continue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FlashaStatusBanner(message = errorMessage, isError = true)
                FlashaStatusBanner(message = infoMessage, isError = false)

                FlashaTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = "Email address",
                    placeholder = "you@example.com",
                    leadingIcon = Icons.Rounded.Email,
                    keyboardType = KeyboardType.Email
                )

                FlashaPasswordField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = "Password",
                    passwordVisible = passwordVisible,
                    onToggleVisibility = onTogglePassword
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = onRememberMeChange
                        )
                        Text(
                            text = "Remember me",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    TextButton(onClick = onForgotPassword) {
                        Text("Forgot?", fontWeight = FontWeight.SemiBold)
                    }
                }

                FlashaGradientButton(
                    text = "Sign in",
                    onClick = onSubmit,
                    isLoading = isLoading,
                    leadingIcon = Icons.AutoMirrored.Rounded.Login
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "New to FLASHA?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onNavigateToRegister) {
                Text("Create account", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ResetPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var visible by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Reset password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Enter your account email and choose a new password.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlashaTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    leadingIcon = Icons.Rounded.Email,
                    keyboardType = KeyboardType.Email
                )
                FlashaPasswordField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = "New password",
                    passwordVisible = visible,
                    onToggleVisibility = { visible = !visible }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(email, newPassword) },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
