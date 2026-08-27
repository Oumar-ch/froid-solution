package com.ranchcode.app.data.repo

import com.ranchcode.app.data.local.JournalDao
import com.ranchcode.app.data.local.JournalEntity
import kotlinx.coroutines.flow.Flow

class JournalRepository(private val dao: JournalDao) {

    fun observeAll(): Flow<List<JournalEntity>> = dao.observeAll()

    fun observeDay(epochDay: Long): Flow<JournalEntity?> = dao.observeDay(epochDay)

    suspend fun save(entry: JournalEntity) =
        dao.upsert(entry.copy(updatedAt = System.currentTimeMillis()))

    suspend fun delete(epochDay: Long) = dao.delete(epochDay)
}
