package com.ranchcode.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ranchcode.app.data.local.Pillar
import com.ranchcode.app.data.prefs.SettingsRepository
import com.ranchcode.app.data.repo.HabitRepository
import com.ranchcode.app.domain.DEFAULT_HELD_THRESHOLD
import com.ranchcode.app.domain.Discipline
import com.ranchcode.app.domain.HARD_HELD_THRESHOLD
import com.ranchcode.app.domain.Rank
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class HabitScore(
    val title: String,
    val pillar: Pillar,
    val currentStreak: Int,
    val bestStreak: Int,
    val rate30: Float
)

data class DayDot(val date: LocalDate, val ratio: Float, val held: Boolean)

data class StatsUiState(
    val loading: Boolean = true,
    val rank: Rank = Rank.SAISONNIER,
    val heldTotal: Int = 0,
    val heldStreak: Int = 0,
    val rate7: Float = 0f,
    val rate30: Float = 0f,
    val pillarRates: Map<Pillar, Float> = emptyMap(),
    val last30: List<DayDot> = emptyList(),
    val habitScores: List<HabitScore> = emptyList()
)

class StatsViewModel(
    habitRepository: HabitRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val today = LocalDate.now()
    private val historyStart = today.minusDays(HISTORY_DAYS)

    val state: StateFlow<StatsUiState> = combine(
        habitRepository.observeActiveHabits(),
        habitRepository.observeChecksBetween(historyStart.toEpochDay(), today.toEpochDay()),
        settingsRepository.settings
    ) { habits, checks, settings ->
        val byHabit = Discipline.checksByHabit(checks)
        val threshold = if (settings.hardMode) HARD_HELD_THRESHOLD else DEFAULT_HELD_THRESHOLD

        val last30 = (29 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val report = Discipline.reportFor(date, habits, byHabit, threshold)
            DayDot(date = date, ratio = report.ratio, held = report.held)
        }

        val heldTotal = Discipline.heldDays(habits, byHabit, historyStart, today, threshold)

        StatsUiState(
            loading = false,
            rank = Rank.forHeldDays(heldTotal),
            heldTotal = heldTotal,
            heldStreak = Discipline.heldStreak(habits, byHabit, today, threshold),
            rate7 = last30.takeLast(7).averageRatio(),
            rate30 = last30.averageRatio(),
            pillarRates = Discipline.pillarRates(habits, byHabit, today.minusDays(29), today),
            last30 = last30,
            habitScores = habits.map { habit ->
                val done = byHabit[habit.id].orEmpty()
                val dueDays = (0..29).map { today.minusDays(it.toLong()) }
                    .filter { habit.isScheduledOn(it.dayOfWeek.value) }
                val doneDays = dueDays.count { it.toEpochDay() in done }
                HabitScore(
                    title = habit.title,
                    pillar = habit.pillar,
                    currentStreak = Discipline.currentStreak(habit, done, today),
                    bestStreak = Discipline.bestStreak(habit, done, historyStart, today),
                    rate30 = if (dueDays.isEmpty()) 0f else doneDays.toFloat() / dueDays.size
                )
            }.sortedByDescending { it.currentStreak }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    private fun List<DayDot>.averageRatio(): Float =
        if (isEmpty()) 0f else map { it.ratio }.average().toFloat()

    private companion object {
        const val HISTORY_DAYS = 400L
    }
}
