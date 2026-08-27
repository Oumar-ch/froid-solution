package com.ranchcode.app.work

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ranchcode.app.data.prefs.RanchSettings
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val WORK_MORNING = "ranch_reminder_morning"
    private const val WORK_EVENING = "ranch_reminder_evening"

    fun sync(context: Context, settings: RanchSettings) {
        val manager = WorkManager.getInstance(context)

        if (settings.morningReminder) {
            manager.enqueueUniquePeriodicWork(
                WORK_MORNING,
                ExistingPeriodicWorkPolicy.UPDATE,
                dailyRequest(ReminderWorker.KIND_MORNING, settings.morningHour, settings.morningMinute)
            )
        } else {
            manager.cancelUniqueWork(WORK_MORNING)
        }

        if (settings.eveningReminder) {
            manager.enqueueUniquePeriodicWork(
                WORK_EVENING,
                ExistingPeriodicWorkPolicy.UPDATE,
                dailyRequest(ReminderWorker.KIND_EVENING, settings.eveningHour, settings.eveningMinute)
            )
        } else {
            manager.cancelUniqueWork(WORK_EVENING)
        }
    }

    private fun dailyRequest(kind: String, hour: Int, minute: Int) =
        PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayUntil(hour, minute).toMinutes(), TimeUnit.MINUTES)
            .setInputData(Data.Builder().putString(ReminderWorker.KEY_KIND, kind).build())
            .addTag(kind)
            .build()

    private fun delayUntil(hour: Int, minute: Int): Duration {
        val now = LocalDateTime.now()
        var target = now.withHour(hour.coerceIn(0, 23))
            .withMinute(minute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)
        if (!target.isAfter(now)) target = target.plusDays(1)
        return Duration.between(now, target)
    }
}
