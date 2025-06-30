package com.karanchuk.auratesttask.repository.action.db

import androidx.room.TypeConverter
import java.time.DayOfWeek

object ActionConverter {

    @TypeConverter
    @JvmStatic
    fun toDayOfWeekList(value: String): List<DayOfWeek> {
        return value.split(",").map { DayOfWeek.of(it.toInt()) }
    }

    @TypeConverter
    @JvmStatic
    fun fromDayOfWeekList(value: List<DayOfWeek>): String {
        return value.joinToString(",") { it.value.toString() }
    }
}