package com.ranchcode.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val ALL_DAYS_MASK = 0b1111111

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val detail: String = "",
    val pillar: Pillar = Pillar.DISCIPLINE,
    /** Bitmask ISO : bit 0 = lundi ... bit 6 = dimanche. */
    val daysMask: Int = ALL_DAYS_MASK,
    /** Poids dans le score du jour (1 = ordinaire, 3 = non negociable). */
    val weight: Int = 1,
    val position: Int = 0,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun isScheduledOn(isoDayOfWeek: Int): Boolean =
        daysMask shr (isoDayOfWeek - 1) and 1 == 1
}

@Entity(
    tableName = "habit_checks",
    primaryKeys = ["habitId", "epochDay"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("epochDay"), Index("habitId")]
)
data class HabitCheckEntity(
    val habitId: Long,
    val epochDay: Long,
    val doneAt: Long = System.currentTimeMillis()
)

/**
 * Le "bilan du soir" : ce qu'on a tenu, ou on a plie, et la seule chose
 * qui compte demain.
 */
@Entity(tableName = "journal")
data class JournalEntity(
    @PrimaryKey val epochDay: Long,
    val held: String = "",
    val folded: String = "",
    val tomorrow: String = "",
    /** 1 = journee molle, 5 = journee de fer. */
    val grit: Int = 3,
    val updatedAt: Long = System.currentTimeMillis()
)
