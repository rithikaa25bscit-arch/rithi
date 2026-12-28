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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.data.auth.FirebaseAuthConfig
import com.flasha.app.ui.components.FlashaBrandBadge
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaHeroBanner
import com.flasha.app.ui.components.FlashaOutlinedButton
import com.flasha.app.ui.components.FlashaPasswordField
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.components.FlashaStatusBanner
import com.flasha.app.ui.components.FlashaTextField
import com.flasha.app.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    savedEmail: String,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: (String) -> Unit,
    onNavigateToGuestLogin: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val authStatusLabel = remember(context) {
        if (FirebaseAuthConfig.isConfigured(context)) "Firebase Auth" else "Offline Secure Auth"
    }

    var email by rememberSaveable(savedEmail) { mutableStateOf(savedEmail) }
    var password by rememberSaveable { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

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
                                authStatusLabel = authStatusLabel,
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
                                onForgotPassword = { onNavigateToForgotPassword(email) },
                                onSubmit = { authViewModel.login(email, password, rememberMe) },
                                onGuestLogin = onNavigateToGuestLogin,
                                onNavigateToRegister = onNavigateToRegister
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 22.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            FlashaBrandBadge(size = 68.dp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "FLASHA",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Learn words. Build confidence. Communicate Better.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            LoginFormSection(
                                email = email,
                                password = password,
                                rememberMe = rememberMe,
                                passwordVisible = passwordVisible,
                                isLoading = uiState.isLoading,
                                errorMessage = uiState.errorMessage,
                                infoMessage = uiState.infoMessage,
                                authStatusLabel = authStatusLabel,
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
                                onForgotPassword = { onNavigateToForgotPassword(email) },
                                onSubmit = { authViewModel.login(email, password, rememberMe) },
                                onGuestLogin = onNavigateToGuestLogin,
                                onNavigateToRegister = onNavigateToRegister
                            )
                        }
                    }
                }
            }
        }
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
                FeatureRow(Icons.Rounded.Shield, "PBKDF2 salted password hashing")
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
    authStatusLabel: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onTogglePassword: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
    onGuestLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FlashaGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Sign in",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Enter your credentials to continue",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = authStatusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f))
                    Text(
                        text = "OR",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f))
                }

                FlashaOutlinedButton(
                    text = "Continue as Guest",
                    onClick = onGuestLogin,
                    leadingIcon = Icons.Rounded.PersonOutline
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
