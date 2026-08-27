package com.ranchcode.app.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ranchcode.app.RanchApp
import com.ranchcode.app.ui.habits.HabitsViewModel
import com.ranchcode.app.ui.journal.JournalViewModel
import com.ranchcode.app.ui.settings.SettingsViewModel
import com.ranchcode.app.ui.stats.StatsViewModel
import com.ranchcode.app.ui.today.TodayViewModel

private fun CreationExtras.ranchApp(): RanchApp = this[APPLICATION_KEY] as RanchApp

/** Une seule fabrique pour tous les ecrans : pas de framework, pas de magie. */
val RanchViewModelFactory = viewModelFactory {
    initializer {
        val container = ranchApp().container
        AppViewModel(container.settingsRepository)
    }
    initializer {
        val container = ranchApp().container
        TodayViewModel(container.habitRepository, container.settingsRepository)
    }
    initializer {
        val container = ranchApp().container
        HabitsViewModel(container.habitRepository)
    }
    initializer {
        val container = ranchApp().container
        JournalViewModel(container.journalRepository)
    }
    initializer {
        val container = ranchApp().container
        StatsViewModel(container.habitRepository, container.settingsRepository)
    }
    initializer {
        val container = ranchApp().container
        SettingsViewModel(container.settingsRepository, container.habitRepository)
    }
}
