package com.flasha.app.data.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.flasha.app.MainActivity
import com.flasha.app.R
import java.util.Calendar

object FlashaNotificationHelper {

    const val CHANNEL_ID = "flasha_daily_reminders"
    private const val CHANNEL_NAME = "Daily Learning Reminders"
    private const val CHANNEL_DESCRIPTION = "Reminders for daily vocabulary goals and challenges"

    const val REQUEST_CODE_DAILY = 2301
    const val NOTIFICATION_ID_DAILY = 2302

    const val EXTRA_GOAL_REMINDER = "extra_goal_reminder"
    const val EXTRA_CHALLENGE_REMINDER = "extra_challenge_reminder"
    const val EXTRA_DAILY_GOAL = "extra_daily_goal"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showReminderNotification(
        context: Context,
        goalReminder: Boolean,
        challengeReminder: Boolean,
        dailyGoal: Int
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val title = when {
            goalReminder && challengeReminder -> "Time for FLASHA!"
            challengeReminder -> "Daily Challenge Ready"
            else -> "Daily Vocabulary Goal"
        }

        val message = when {
            goalReminder && challengeReminder ->
                "Practice $dailyGoal words today and complete your 5-question daily challenge."
            challengeReminder ->
                "Your 5-question FLASHA daily challenge is waiting for you."
            else ->
                "Keep your streak alive — aim for $dailyGoal words today."
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DAILY, notification)
        }
    }

    fun scheduleDailyReminder(
        context: Context,
        hour: Int,
        minute: Int,
        goalReminder: Boolean,
        challengeReminder: Boolean,
        dailyGoal: Int
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_GOAL_REMINDER, goalReminder)
            putExtra(EXTRA_CHALLENGE_REMINDER, challengeReminder)
            putExtra(EXTRA_DAILY_GOAL, dailyGoal)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val goalReminder = intent.getBooleanExtra(FlashaNotificationHelper.EXTRA_GOAL_REMINDER, true)
        val challengeReminder = intent.getBooleanExtra(FlashaNotificationHelper.EXTRA_CHALLENGE_REMINDER, true)
        val dailyGoal = intent.getIntExtra(FlashaNotificationHelper.EXTRA_DAILY_GOAL, 8)
        FlashaNotificationHelper.showReminderNotification(
            context = context,
            goalReminder = goalReminder,
            challengeReminder = challengeReminder,
            dailyGoal = dailyGoal
        )
    }
}
