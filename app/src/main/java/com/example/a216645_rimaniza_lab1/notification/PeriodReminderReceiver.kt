package com.example.a216645_rimaniza_lab1.notification

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.a216645_rimaniza_lab1.MainActivity
import com.example.a216645_rimaniza_lab1.data.database.LunaCycleDatabase
import com.example.a216645_rimaniza_lab1.data.entity.ProfileEntity
import com.example.a216645_rimaniza_lab1.data.entity.ReminderEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class PeriodReminderReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (
            intent.action !=
            NotificationScheduler.ACTION_REMINDER
        ) return

        val ownerUid = intent.getStringExtra(
            NotificationScheduler.EXTRA_OWNER_UID
        ) ?: return

        val receivedKey = intent.getStringExtra(
            NotificationScheduler.EXTRA_SCHEDULE_KEY
        ) ?: return

        // Ignore reminders belonging to another user
        if (
            ownerUid != NotificationScheduler.currentUserId()
        ) return

        val pendingResult = goAsync()

        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val dao = LunaCycleDatabase.getDatabase(
                    context = appContext,
                    userId = ownerUid
                ).cycleDao()

                val reminder = dao.getReminder().first()
                    ?: ReminderEntity()

                val profile = dao.getProfile().first()
                    ?: ProfileEntity()

                val periodDates = dao.getAllPeriods()
                    .first()
                    .map { it.date }

                if (!reminder.isEnabled) return@launch

                val predictedPeriod =
                    calculatePredictedPeriod(
                        periodDates,
                        profile.cycleLength
                    ) ?: return@launch

                val currentKey =
                    NotificationScheduler.scheduleKey(
                        predictedPeriod,
                        reminder,
                        ownerUid
                    )

                if (receivedKey != currentKey) {
                    return@launch
                }

                val triggerMillis =
                    NotificationScheduler.triggerTime(
                        predictedPeriod,
                        reminder
                    )

                if (
                    System.currentTimeMillis() < triggerMillis ||
                    LocalDate.now().isAfter(predictedPeriod)
                ) return@launch

                withContext(Dispatchers.Main.immediate) {

                    if (
                        ownerUid == NotificationScheduler.currentUserId() &&
                        !NotificationScheduler.wasDelivered(
                            appContext,
                            currentKey
                        )
                    ) {

                        val posted = showNotification(
                            context = appContext,
                            ownerUid = ownerUid
                        )

                        if (posted) {

                            NotificationScheduler.markDelivered(
                                appContext,
                                currentKey
                            )
                        }
                    }
                }

            } catch (e: Exception) {

                Log.e(
                    "LunaCycleReminder",
                    "Unable to display reminder",
                    e
                )

            } finally {

                pendingResult.finish()
            }
        }
    }

    companion object {

        fun showNotification(
            context: Context,
            ownerUid: String? =
                NotificationScheduler.currentUserId()
        ): Boolean {

            if (
                ownerUid == null ||
                ownerUid != NotificationScheduler.currentUserId()
            ) return false

            NotificationScheduler.createNotificationChannel(
                context
            )

            if (
                !NotificationScheduler.canPostNotifications(
                    context
                )
            ) return false

            val openAppIntent = Intent(
                context,
                MainActivity::class.java
            ).apply {

                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                3001,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(
                context,
                NotificationScheduler.CHANNEL_ID
            )
                .setSmallIcon(
                    android.R.drawable.ic_dialog_info
                )
                .setContentTitle("Your cycle reminder")
                .setContentText(
                    "Open LunaCycle to view your upcoming cycle information."
                )
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            return try {

                NotificationManagerCompat
                    .from(context)
                    .notify(
                        NotificationScheduler.NOTIFICATION_ID,
                        notification
                    )

                true

            } catch (e: SecurityException) {

                false
            }
        }
    }
}

// Calculate predicted period from recorded dates
internal fun calculatePredictedPeriod(
    dates: List<String>,
    cycleLength: Int
): LocalDate? {

    val recordedDates = dates.mapNotNull {

        runCatching {
            LocalDate.parse(it)
        }.getOrNull()

    }.toSet()

    var latestStart = recordedDates.maxOrNull()
        ?: return null

    while (
        latestStart.minusDays(1) in recordedDates
    ) {

        latestStart = latestStart.minusDays(1)
    }

    return latestStart.plusDays(
        cycleLength.toLong()
    )
}