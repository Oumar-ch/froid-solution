package com.ranchcode.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ranchcode.app.data.prefs.SettingsRepository
import com.ranchcode.app.data.repo.HabitRepository
import com.ranchcode.app.domain.DEFAULT_HELD_THRESHOLD
import com.ranchcode.app.domain.DayReport
import com.ranchcode.app.domain.HARD_HELD_THRESHOLD
import com.ranchcode.app.domain.Discipline
import com.ranchcode.app.domain.Rank
import com.ranchcode.app.domain.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

data class TodayUiState(
    val loading: Boolean = true,
    val date: LocalDate = LocalDate.now(),
    val isToday: Boolean = true,
    val report: DayReport? = null,
    val greeting: String = "",
    val quote: String = "",
    val verdict: String = "",
    val heldStreak: Int = 0,
    val heldTotal: Int = 0,
    val rank: Rank = Rank.SAISONNIER
)

class TodayViewModel(
    private val habitRepository: HabitRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val historyStart = LocalDate.now().minusDays(HISTORY_DAYS)
    private val selectedDate = MutableStateFlow(LocalDate.now())

    val state: StateFlow<TodayUiState> = combine(
        habitRepository.observeActiveHabits(),
        habitRepository.observeChecksBetween(
            historyStart.toEpochDay(),
            LocalDate.now().plusDays(1).toEpochDay()
        ),
        settingsRepository.settings,
        selectedDate
    ) { habits, checks, settings, date ->
        val byHabit = Discipline.checksByHabit(checks)
        val threshold = if (settings.hardMode) HARD_HELD_THRESHOLD else DEFAULT_HELD_THRESHOLD
        val report = Discipline.reportFor(date, habits, byHabit, threshold)
        val today = LocalDate.now()
        val heldTotal = Discipline.heldDays(habits, byHabit, historyStart, today, threshold)

        TodayUiState(
            loading = false,
            date = date,
            isToday = date == today,
            report = report,
            greeting = Voice.greeting(settings.name, LocalDateTime.now().hour),
            quote = Voice.quoteOfDay(date),
            verdict = Voice.verdict(report.percent, report.totalCount - report.doneCount),
            heldStreak = Discipline.heldStreak(habits, byHabit, today, threshold),
            heldTotal = heldTotal,
            rank = Rank.forHeldDays(heldTotal)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState())

    fun toggle(habitId: Long) {
        val day = selectedDate.value.toEpochDay()
        viewModelScope.launch { habitRepository.toggle(habitId, day) }
    }

    fun previousDay() {
        selectedDate.value = selectedDate.value.minusDays(1)
    }

    fun nextDay() {
        val next = selectedDate.value.plusDays(1)
        if (!next.isAfter(LocalDate.now())) selectedDate.value = next
    }

    fun goToToday() {
        selectedDate.value = LocalDate.now()
    }

    private companion object {
        const val HISTORY_DAYS = 400L
    }
}
