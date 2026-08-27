package com.ranchcode.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ranchcode.app.data.prefs.RanchSettings
import com.ranchcode.app.data.prefs.SettingsRepository
import com.ranchcode.app.data.repo.HabitRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val habitRepository: HabitRepository
) : ViewModel() {

    val settings: StateFlow<RanchSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RanchSettings())

    fun setName(name: String) {
        viewModelScope.launch { settingsRepository.setName(name) }
    }

    fun setMorning(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch { settingsRepository.setMorningReminder(enabled, hour, minute) }
    }

    fun setEvening(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch { settingsRepository.setEveningReminder(enabled, hour, minute) }
    }

    fun setHardMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHardMode(enabled) }
    }

    fun restoreDefaultProgram() {
        viewModelScope.launch { habitRepository.restoreDefaultProgram() }
    }
}
