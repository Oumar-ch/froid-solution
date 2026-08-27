package com.ranchcode.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ranch_settings")

data class RanchSettings(
    val name: String = "",
    val onboardingDone: Boolean = false,
    val morningReminder: Boolean = true,
    val morningHour: Int = 5,
    val morningMinute: Int = 0,
    val eveningReminder: Boolean = true,
    val eveningHour: Int = 21,
    val eveningMinute: Int = 30,
    val hardMode: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val ONBOARDING = booleanPreferencesKey("onboarding_done")
        val MORNING = booleanPreferencesKey("morning_reminder")
        val MORNING_HOUR = intPreferencesKey("morning_hour")
        val MORNING_MINUTE = intPreferencesKey("morning_minute")
        val EVENING = booleanPreferencesKey("evening_reminder")
        val EVENING_HOUR = intPreferencesKey("evening_hour")
        val EVENING_MINUTE = intPreferencesKey("evening_minute")
        val HARD_MODE = booleanPreferencesKey("hard_mode")
    }

    val settings: Flow<RanchSettings> = context.dataStore.data.map { it.toSettings() }

    suspend fun setName(value: String) = update { it[Keys.NAME] = value.trim() }

    suspend fun setOnboardingDone(value: Boolean) = update { it[Keys.ONBOARDING] = value }

    suspend fun setMorningReminder(enabled: Boolean, hour: Int, minute: Int) = update {
        it[Keys.MORNING] = enabled
        it[Keys.MORNING_HOUR] = hour
        it[Keys.MORNING_MINUTE] = minute
    }

    suspend fun setEveningReminder(enabled: Boolean, hour: Int, minute: Int) = update {
        it[Keys.EVENING] = enabled
        it[Keys.EVENING_HOUR] = hour
        it[Keys.EVENING_MINUTE] = minute
    }

    suspend fun setHardMode(value: Boolean) = update { it[Keys.HARD_MODE] = value }

    private suspend fun update(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.dataStore.edit { prefs -> block(prefs) }
    }

    private fun Preferences.toSettings() = RanchSettings(
        name = this[Keys.NAME].orEmpty(),
        onboardingDone = this[Keys.ONBOARDING] ?: false,
        morningReminder = this[Keys.MORNING] ?: true,
        morningHour = this[Keys.MORNING_HOUR] ?: 5,
        morningMinute = this[Keys.MORNING_MINUTE] ?: 0,
        eveningReminder = this[Keys.EVENING] ?: true,
        eveningHour = this[Keys.EVENING_HOUR] ?: 21,
        eveningMinute = this[Keys.EVENING_MINUTE] ?: 30,
        hardMode = this[Keys.HARD_MODE] ?: false
    )
}
