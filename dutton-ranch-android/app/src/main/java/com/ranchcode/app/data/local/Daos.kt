package com.ranchcode.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits WHERE archived = 0 ORDER BY position ASC, id ASC")
    fun observeActive(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY archived ASC, position ASC, id ASC")
    fun observeAll(): Flow<List<HabitEntity>>

    @Query("SELECT COUNT(*) FROM habits")
    suspend fun count(): Int

    @Query("SELECT title FROM habits")
    suspend fun allTitles(): List<String>

    @Query("SELECT COALESCE(MAX(position), -1) FROM habits")
    suspend fun maxPosition(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(habits: List<HabitEntity>)

    @Update
    suspend fun update(habit: HabitEntity)

    @Delete
    suspend fun delete(habit: HabitEntity)

    @Query("SELECT * FROM habit_checks WHERE epochDay BETWEEN :from AND :to")
    fun observeChecksBetween(from: Long, to: Long): Flow<List<HabitCheckEntity>>

    @Query("SELECT * FROM habit_checks WHERE habitId = :habitId ORDER BY epochDay DESC")
    suspend fun checksFor(habitId: Long): List<HabitCheckEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun check(entry: HabitCheckEntity)

    @Query("DELETE FROM habit_checks WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun uncheck(habitId: Long, epochDay: Long)

    @Query("SELECT COUNT(*) FROM habit_checks WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun isChecked(habitId: Long, epochDay: Long): Int
}

@Dao
interface JournalDao {

    @Query("SELECT * FROM journal ORDER BY epochDay DESC")
    fun observeAll(): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journal WHERE epochDay = :epochDay")
    fun observeDay(epochDay: Long): Flow<JournalEntity?>

    @Upsert
    suspend fun upsert(entry: JournalEntity)

    @Query("DELETE FROM journal WHERE epochDay = :epochDay")
    suspend fun delete(epochDay: Long)
}
