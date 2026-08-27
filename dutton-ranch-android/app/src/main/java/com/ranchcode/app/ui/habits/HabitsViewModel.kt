package com.ranchcode.app.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ranchcode.app.data.local.HabitEntity
import com.ranchcode.app.data.repo.HabitRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HabitsViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    val habits: StateFlow<List<HabitEntity>> = repository.observeAllHabits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(habit: HabitEntity) {
        viewModelScope.launch {
            if (habit.id == 0L) repository.addHabit(habit) else repository.updateHabit(habit)
        }
    }

    fun delete(habit: HabitEntity) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    fun toggleArchived(habit: HabitEntity) {
        viewModelScope.launch { repository.setArchived(habit, !habit.archived) }
    }

    fun restoreDefaults() {
        viewModelScope.launch { repository.restoreDefaultProgram() }
    }
}
