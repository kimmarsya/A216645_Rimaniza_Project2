package com.example.a216645_rimaniza_lab1.notification

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.a216645_rimaniza_lab1.data.entity.ReminderEntity
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalDate
import java.time.ZoneId

object NotificationScheduler {

    const val CHANNEL_ID = "lunacycle_period_reminders"

    const val NOTIFICATION_ID = 1001

    const val ACTION_REMINDER =
        "lunacycle.ACTION_PERIOD_REMINDER"

    const val EXTRA_SCHEDULE_KEY = "schedule_key"

    const val EXTRA_OWNER_UID = "owner_uid"

    private const val REQUEST_CODE = 2001

    private const val PREFS_NAME =
        "lunacycle_notification_state"

    // Current authenticated user
    fun currentUserId(): String? {

        return FirebaseAuth.getInstance()
            .currentUser
            ?.takeUnless { it.isAnonymous }
            ?.uid
    }

    // Notification channel
    fun createNotificationChannel(context: Context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Cycle Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {

                description = "Upcoming cycle reminders"

                lockscreenVisibility =
                    android.app.Notification.VISIBILITY_PRIVATE
            }

            context.getSystemService(
                NotificationManager::class.java
            ).createNotificationChannel(channel)
        }
    }

    // Check notification permission
    fun canPostNotifications(context: Context): Boolean {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) return false
        }

        return NotificationManagerCompat
            .from(context)
            .areNotificationsEnabled()
    }

    // Schedule key includes account UID
    fun scheduleKey(
        predictedPeriod: LocalDate,
        reminder: ReminderEntity,
        ownerUid: String
    ): String {

        return "${ownerUid}_${predictedPeriod}_" +
                "${reminder.daysBefore}_" +
                "${reminder.hour}_${reminder.minute}"
    }

    // Calculate reminder trigger time
    fun triggerTime(
        predictedPeriod: LocalDate,
        reminder: ReminderEntity
    ): Long {

        return predictedPeriod
            .minusDays(reminder.daysBefore.toLong())
            .atTime(reminder.hour, reminder.minute)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    // Check if reminder was already delivered
    fun wasDelivered(
        context: Context,
        key: String
    ): Boolean {

        return context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).getBoolean("delivered_$key", false)
    }

    fun markDelivered(
        context: Context,
        key: String
    ) {

        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean("delivered_$key", true)
            .apply()
    }

    // Schedule reminder
    fun scheduleReminder(
        context: Context,
        predictedPeriod: LocalDate?,
        reminder: ReminderEntity,
        ownerUid: String? = currentUserId()
    ) {

        if (
            ownerUid == null ||
            ownerUid != currentUserId()
        ) return

        cancelReminder(context)

        createNotificationChannel(context)

        if (!reminder.isEnabled) return

        if (predictedPeriod == null) return

        if (!canPostNotifications(context)) return

        val key = scheduleKey(
            predictedPeriod,
            reminder,
            ownerUid
        )

        if (wasDelivered(context, key)) return

        val triggerMillis = triggerTime(
            predictedPeriod,
            reminder
        )

        if (triggerMillis <= System.currentTimeMillis()) {
            return
        }

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val intent = Intent(
            context,
            PeriodReminderReceiver::class.java
        ).apply {

            action = ACTION_REMINDER

            putExtra(EXTRA_SCHEDULE_KEY, key)

            putExtra(EXTRA_OWNER_UID, ownerUid)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerMillis,
            pendingIntent
        )
    }

    // Cancel previous reminder
    fun cancelReminder(context: Context) {

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val intent = Intent(
            context,
            PeriodReminderReceiver::class.java
        ).apply {

            action = ACTION_REMINDER
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or
                    PendingIntent.FLAG_IMMUTABLE
        )

        pendingIntent?.let {

            alarmManager.cancel(it)

            it.cancel()
        }
    }
}