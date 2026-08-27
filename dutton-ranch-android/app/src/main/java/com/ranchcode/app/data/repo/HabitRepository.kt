package com.ranchcode.app.data.repo

import com.ranchcode.app.data.local.HabitCheckEntity
import com.ranchcode.app.data.local.HabitDao
import com.ranchcode.app.data.local.HabitEntity
import com.ranchcode.app.data.local.SeedData
import kotlinx.coroutines.flow.Flow

class HabitRepository(private val dao: HabitDao) {

    fun observeActiveHabits(): Flow<List<HabitEntity>> = dao.observeActive()

    fun observeAllHabits(): Flow<List<HabitEntity>> = dao.observeAll()

    fun observeChecksBetween(from: Long, to: Long): Flow<List<HabitCheckEntity>> =
        dao.observeChecksBetween(from, to)

    suspend fun setChecked(habitId: Long, epochDay: Long, checked: Boolean) {
        if (checked) {
            dao.check(HabitCheckEntity(habitId = habitId, epochDay = epochDay))
        } else {
            dao.uncheck(habitId, epochDay)
        }
    }

    suspend fun toggle(habitId: Long, epochDay: Long) {
        val alreadyDone = dao.isChecked(habitId, epochDay) > 0
        setChecked(habitId, epochDay, !alreadyDone)
    }

    suspend fun addHabit(habit: HabitEntity): Long {
        val position = dao.maxPosition() + 1
        return dao.insert(habit.copy(position = position))
    }

    suspend fun updateHabit(habit: HabitEntity) = dao.update(habit)

    suspend fun deleteHabit(habit: HabitEntity) = dao.delete(habit)

    suspend fun setArchived(habit: HabitEntity, archived: Boolean) =
        dao.update(habit.copy(archived = archived))

    /**
     * Reinjecte les habitudes du programme de depart qui ont ete supprimees,
     * sans toucher a celles que l'utilisateur a ecrites lui-meme.
     */
    suspend fun restoreDefaultProgram() {
        val existing = dao.allTitles()
        val missing = SeedData.habits.filter { seed ->
            existing.none { it.equals(seed.title, ignoreCase = true) }
        }
        if (missing.isEmpty()) return
        var position = dao.maxPosition()
        dao.insertAll(
            missing.map { seed ->
                position += 1
                seed.copy(id = 0, position = position)
            }
        )
    }
}
