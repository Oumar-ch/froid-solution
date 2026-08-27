package com.ranchcode.app.ui.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ranchcode.app.data.local.JournalEntity
import com.ranchcode.app.data.repo.JournalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** `entry` a `null` signifie "pas encore de bilan ecrit pour ce jour". */
data class JournalDay(val epochDay: Long, val entry: JournalEntity?)

class JournalViewModel(
    private val repository: JournalRepository
) : ViewModel() {

    private val today: Long = LocalDate.now().toEpochDay()

    /** `null` = chargement en cours. */
    val todayEntry: StateFlow<JournalDay?> = repository.observeDay(today)
        .map { JournalDay(today, it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val history: StateFlow<List<JournalEntity>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(held: String, folded: String, tomorrow: String, grit: Int) {
        viewModelScope.launch {
            repository.save(
                JournalEntity(
                    epochDay = today,
                    held = held.trim(),
                    folded = folded.trim(),
                    tomorrow = tomorrow.trim(),
                    grit = grit
                )
            )
        }
    }

    fun delete(epochDay: Long) {
        viewModelScope.launch { repository.delete(epochDay) }
    }
}
