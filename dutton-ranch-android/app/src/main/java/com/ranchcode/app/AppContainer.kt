package com.ranchcode.app

import android.content.Context
import com.ranchcode.app.data.local.RanchDatabase
import com.ranchcode.app.data.prefs.SettingsRepository
import com.ranchcode.app.data.repo.HabitRepository
import com.ranchcode.app.data.repo.JournalRepository

/**
 * Injection de dependances a la main : l'application est petite, une caisse a
 * outils suffit.
 */
class AppContainer(context: Context) {

    private val database: RanchDatabase = RanchDatabase.get(context)

    val habitRepository: HabitRepository = HabitRepository(database.habitDao())
    val journalRepository: JournalRepository = JournalRepository(database.journalDao())
    val settingsRepository: SettingsRepository = SettingsRepository(context.applicationContext)
}
