package com.flasha.app.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.data.notifications.FlashaNotificationHelper
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaOutlinedButton
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.components.FlashaStatusBanner
import com.flasha.app.ui.viewmodel.ProfileViewModel

private val themeOptions = listOf("light" to "Light", "dark" to "Dark", "system" to "System")
private val textSizeOptions = listOf("small" to "Small", "normal" to "Normal", "large" to "Large")
private val speedOptions = listOf("slow" to "Slow", "normal" to "Normal", "fast" to "Fast")
private val settingsGoalPresets = listOf(5, 8, 10, 15, 20)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    profileViewModel: ProfileViewModel,
    onNavigateBack: () -> Unit
) {
    val themeMode by profileViewModel.themeMode.collectAsStateWithLifecycle()
    val textSize by profileViewModel.textSize.collectAsStateWithLifecycle()
    val speechSpeed by profileViewModel.speechSpeed.collectAsStateWithLifecycle()
    val dailyGoal by profileViewModel.dailyGoal.collectAsStateWithLifecycle()
    val notifications by profileViewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val reminderHour by profileViewModel.reminderHour.collectAsStateWithLifecycle()
    val reminderMinute by profileViewModel.reminderMinute.collectAsStateWithLifecycle()
    val goalReminder by profileViewModel.goalReminderEnabled.collectAsStateWithLifecycle()
    val challengeReminder by profileViewModel.challengeReminderEnabled.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var statusBanner by rememberSaveable { mutableStateOf<String?>(null) }

    val scheduleCurrent: (Int, Int, Boolean, Boolean, Int) -> Unit = { h, m, goalOn, chalOn, goalVal ->
        FlashaNotificationHelper.scheduleDailyReminder(
            context = context,
            hour = h,
            minute = m,
            goalReminder = goalOn,
            challengeReminder = chalOn,
            dailyGoal = goalVal
        )
        val formatted = String.format("%02d:%02d", h, m)
        statusBanner = "Daily reminder scheduled for $formatted."
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            profileViewModel.setNotificationsEnabled(true)
            scheduleCurrent(reminderHour, reminderMinute, goalReminder, challengeReminder, dailyGoal)
        } else {
            profileViewModel.setNotificationsEnabled(false)
            FlashaNotificationHelper.cancelDailyReminder(context)
            statusBanner = "Notification permission denied. Enable it in system settings to get reminders."
        }
    }

    val openTimePicker = {
        TimePickerDialog(
            context,
            { _, pickedHour, pickedMinute ->
                profileViewModel.setReminderTime(pickedHour, pickedMinute)
                if (notifications && FlashaNotificationHelper.hasNotificationPermission(context)) {
                    scheduleCurrent(pickedHour, pickedMinute, goalReminder, challengeReminder, dailyGoal)
                }
            },
            reminderHour,
            reminderMinute,
            true
        ).show()
    }
    var confirmClearHistory by rememberSaveable { mutableStateOf(false) }
    var confirmResetProgress by rememberSaveable { mutableStateOf(false) }
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var showPrivacy by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
            FlashaResponsiveContainer(maxWidth = 620.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    FlashaStatusBanner(message = statusBanner, isError = false)

                    // Appearance & Reading
                    FlashaGlassCard(contentPadding = 18.dp, cornerRadius = 20.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SettingsGroupHeader(Icons.Rounded.Palette, "Theme")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                themeOptions.forEach { (id, label) ->
                                    FilterChip(
                                        selected = themeMode == id,
                                        onClick = { profileViewModel.setThemeMode(id) },
                                        label = { Text(label) },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            SettingsGroupHeader(Icons.Rounded.FormatSize, "Text Size")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                textSizeOptions.forEach { (id, label) ->
                                    FilterChip(
                                        selected = textSize == id,
                                        onClick = { profileViewModel.setTextSize(id) },
                                        label = { Text(label) },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Learning & Audio
                    FlashaGlassCard(contentPadding = 18.dp, cornerRadius = 20.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SettingsGroupHeader(Icons.Rounded.RecordVoiceOver, "Pronunciation Speed")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                speedOptions.forEach { (id, label) ->
                                    FilterChip(
                                        selected = speechSpeed == id,
                                        onClick = { profileViewModel.setSpeechSpeed(id) },
                                        label = { Text(label) },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            SettingsGroupHeader(Icons.Rounded.TrackChanges, "Daily Goal (words)")
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                settingsGoalPresets.forEach { preset ->
                                    FilterChip(
                                        selected = dailyGoal == preset,
                                        onClick = { profileViewModel.setDailyGoal(preset) },
                                        label = { Text("$preset") },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SettingsGroupHeader(Icons.Rounded.Notifications, "Study Reminders")
                                Switch(
                                    checked = notifications,
                                    onCheckedChange = { enabled ->
                                        if (enabled) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                !FlashaNotificationHelper.hasNotificationPermission(context)
                                            ) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                profileViewModel.setNotificationsEnabled(true)
                                                scheduleCurrent(reminderHour, reminderMinute, goalReminder, challengeReminder, dailyGoal)
                                            }
                                        } else {
                                            profileViewModel.setNotificationsEnabled(false)
                                            FlashaNotificationHelper.cancelDailyReminder(context)
                                            statusBanner = "Daily reminders cancelled."
                                        }
                                    }
                                )
                            }

                            if (notifications) {
                                val formattedTime = String.format("%02d:%02d", reminderHour, reminderMinute)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = openTimePicker)
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = "Reminder time",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Reminder time",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Learning goal reminder", style = MaterialTheme.typography.bodyMedium)
                                    Switch(
                                        checked = goalReminder,
                                        onCheckedChange = { enabled ->
                                            profileViewModel.setGoalReminderEnabled(enabled)
                                            if (FlashaNotificationHelper.hasNotificationPermission(context)) {
                                                scheduleCurrent(reminderHour, reminderMinute, enabled, challengeReminder, dailyGoal)
                                            }
                                        }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Daily challenge reminder", style = MaterialTheme.typography.bodyMedium)
                                    Switch(
                                        checked = challengeReminder,
                                        onCheckedChange = { enabled ->
                                            profileViewModel.setChallengeReminderEnabled(enabled)
                                            if (FlashaNotificationHelper.hasNotificationPermission(context)) {
                                                scheduleCurrent(reminderHour, reminderMinute, goalReminder, enabled, dailyGoal)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Data & Info Actions
                    FlashaGlassCard(contentPadding = 10.dp, cornerRadius = 20.dp) {
                        Column {
                            SettingsActionRow(
                                icon = Icons.Rounded.DeleteSweep,
                                title = "Clear search history",
                                subtitle = "Remove all recent dictionary searches",
                                onClick = { confirmClearHistory = true }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                            )
                            SettingsActionRow(
                                icon = Icons.Rounded.RestartAlt,
                                title = "Reset learning progress",
                                subtitle = "Mark all words as unlearned",
                                iconTint = MaterialTheme.colorScheme.error,
                                onClick = { confirmResetProgress = true }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                            )
                            SettingsActionRow(
                                icon = Icons.Rounded.Info,
                                title = "About FLASHA",
                                subtitle = "Version 1.0.0 • Learn words daily",
                                onClick = { showAbout = true }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                            )
                            SettingsActionRow(
                                icon = Icons.Rounded.PrivacyTip,
                                title = "Privacy Policy",
                                subtitle = "How your data is stored locally",
                                onClick = { showPrivacy = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    FlashaOutlinedButton(
                        text = "Logout",
                        leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                        contentColor = MaterialTheme.colorScheme.error,
                        onClick = { confirmLogout = true }
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }
    }

    if (confirmClearHistory) {
        ConfirmDestructiveDialog(
            title = "Clear search history?",
            message = "This will permanently delete all recent searches from your local dictionary.",
            confirmLabel = "Clear",
            onDismiss = { confirmClearHistory = false },
            onConfirm = {
                profileViewModel.clearSearchHistory()
                confirmClearHistory = false
                statusBanner = "Search history cleared."
            }
        )
    }

    if (confirmResetProgress) {
        ConfirmDestructiveDialog(
            title = "Reset learning progress?",
            message = "All vocabulary words will be marked as unlearned. Your saved favorites remain intact.",
            confirmLabel = "Reset",
            onDismiss = { confirmResetProgress = false },
            onConfirm = {
                profileViewModel.resetProgress()
                confirmResetProgress = false
                statusBanner = "Learning progress reset."
            }
        )
    }

    if (confirmLogout) {
        ConfirmDestructiveDialog(
            title = "Log out of FLASHA?",
            message = "You can sign back in anytime. Your local vocabulary data stays on this device.",
            confirmLabel = "Logout",
            onDismiss = { confirmLogout = false },
            onConfirm = {
                confirmLogout = false
                profileViewModel.logout()
            }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("About FLASHA") },
            text = {
                Text(
                    "FLASHA v1.0.0\n\nLearn words. Build confidence. Communicate Better.\n\nBuilt with Kotlin, Jetpack Compose, Material 3, Room Database, and DataStore."
                )
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text("Close") }
            }
        )
    }

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Privacy") },
            text = {
                Text(
                    "Your vocabulary progress, favorites, search history, and completed sentences are stored locally on your device using Room Database and DataStore.\n\nPasswords are never stored in plain text — FLASHA uses salted PBKDF2-HMAC-SHA256 hashing."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacy = false }) { Text("Got it") }
            }
        )
    }
}

@Composable
private fun SettingsGroupHeader(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ConfirmDestructiveDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
