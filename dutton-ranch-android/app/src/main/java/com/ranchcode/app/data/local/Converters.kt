package com.ranchcode.app.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun pillarToString(pillar: Pillar): String = pillar.name

    @TypeConverter
    fun stringToPillar(value: String): Pillar = Pillar.fromName(value)
}
