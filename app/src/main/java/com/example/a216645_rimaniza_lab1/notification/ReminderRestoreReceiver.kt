package com.example.a216645_rimaniza_lab1.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.a216645_rimaniza_lab1.data.database.LunaCycleDatabase
import com.example.a216645_rimaniza_lab1.data.entity.ProfileEntity
import com.example.a216645_rimaniza_lab1.data.entity.ReminderEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReminderRestoreReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val supportedActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED
        )

        if (intent.action !in supportedActions) return

        val ownerUid =
            NotificationScheduler.currentUserId()

        if (ownerUid == null) {

            NotificationScheduler.cancelReminder(context)

            return
        }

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

                val predictedPeriod =
                    calculatePredictedPeriod(
                        dates = periodDates,
                        cycleLength = profile.cycleLength
                    )

                withContext(Dispatchers.Main.immediate) {

                    NotificationScheduler.scheduleReminder(
                        context = appContext,
                        predictedPeriod = predictedPeriod,
                        reminder = reminder,
                        ownerUid = ownerUid
                    )
                }

            } catch (e: Exception) {

                Log.e(
                    "LunaCycleReminder",
                    "Unable to restore reminder",
                    e
                )

            } finally {

                pendingResult.finish()
            }
        }
    }
}