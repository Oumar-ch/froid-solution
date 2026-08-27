package com.ranchcode.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ranchcode.app.data.prefs.RanchSettings
import com.ranchcode.app.data.prefs.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    /** `null` tant que les reglages ne sont pas lus : evite un onboarding qui clignote. */
    val settings: StateFlow<RanchSettings?> = settingsRepository.settings
        .map { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun finishOnboarding(name: String) {
        viewModelScope.launch {
            settingsRepository.setName(name)
            settingsRepository.setOnboardingDone(true)
        }
    }
}
