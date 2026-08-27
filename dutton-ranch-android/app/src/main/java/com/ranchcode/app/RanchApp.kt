package com.ranchcode.app

import android.app.Application
import com.ranchcode.app.work.Notifications
import com.ranchcode.app.work.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class RanchApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Notifications.ensureChannel(this)

        // Les rappels suivent les reglages : on les reprogramme a chaque changement.
        container.settingsRepository.settings
            .distinctUntilChanged()
            .onEach { ReminderScheduler.sync(this, it) }
            .launchIn(appScope)
    }
}
