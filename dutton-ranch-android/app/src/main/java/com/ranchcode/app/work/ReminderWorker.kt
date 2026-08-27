package com.ranchcode.app.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ranchcode.app.RanchApp
import com.ranchcode.app.domain.Discipline
import com.ranchcode.app.domain.Voice
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Le rappel du matin remet le code en tete ; celui du soir demande des comptes
 * sur ce qui reste ouvert.
 */
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val kind = inputData.getString(KEY_KIND) ?: KIND_MORNING
        val container = (applicationContext as RanchApp).container
        val settings = container.settingsRepository.settings.first()
        val name = settings.name

        return try {
            when (kind) {
                KIND_MORNING -> {
                    if (!settings.morningReminder) return Result.success()
                    val title = if (name.isBlank()) "Debout." else "Debout, $name."
                    Notifications.show(
                        applicationContext,
                        Notifications.MORNING_ID,
                        title,
                        Voice.quoteOfDay(LocalDate.now())
                    )
                }

                KIND_EVENING -> {
                    if (!settings.eveningReminder) return Result.success()
                    val today = LocalDate.now()
                    val habits = container.habitRepository.observeActiveHabits().first()
                    val checks = container.habitRepository
                        .observeChecksBetween(today.toEpochDay(), today.toEpochDay())
                        .first()
                    val report = Discipline.reportFor(
                        today,
                        habits,
                        Discipline.checksByHabit(checks)
                    )
                    val remaining = report.totalCount - report.doneCount
                    Notifications.show(
                        applicationContext,
                        Notifications.EVENING_ID,
                        "Bilan du soir : ${report.doneCount}/${report.totalCount}",
                        Voice.verdict(report.percent, remaining)
                    )
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val KEY_KIND = "kind"
        const val KIND_MORNING = "morning"
        const val KIND_EVENING = "evening"
    }
}
