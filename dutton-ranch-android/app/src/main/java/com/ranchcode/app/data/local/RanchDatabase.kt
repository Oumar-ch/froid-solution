package com.ranchcode.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [HabitEntity::class, HabitCheckEntity::class, JournalEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class RanchDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun journalDao(): JournalDao

    companion object {
        @Volatile
        private var instance: RanchDatabase? = null

        fun get(context: Context): RanchDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }

        private fun build(context: Context): RanchDatabase =
            Room.databaseBuilder(context, RanchDatabase::class.java, "ranch.db")
                .addCallback(seedCallback)
                .build()

        /**
         * Le programme de depart est ecrit directement en SQL a la creation de
         * la base : pas besoin d'attendre que le DAO soit disponible.
         */
        private val seedCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                SeedData.habits.forEach { habit ->
                    db.execSQL(
                        """
                        INSERT INTO habits
                            (title, detail, pillar, daysMask, weight, position, archived, createdAt)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                        """.trimIndent(),
                        arrayOf(
                            habit.title,
                            habit.detail,
                            habit.pillar.name,
                            habit.daysMask,
                            habit.weight,
                            habit.position,
                            0,
                            System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }
}
