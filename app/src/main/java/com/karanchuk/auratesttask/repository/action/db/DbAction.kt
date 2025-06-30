package com.karanchuk.auratesttask.repository.action.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import java.time.DayOfWeek

@Entity(
    tableName = "action_table",
)
@TypeConverters(ActionConverter::class)
data class DbAction(
    @PrimaryKey val type: String,
    val enabled: Boolean,
    val priority: Int,
    val validDays: List<DayOfWeek>,
    val coolDown: Long,
    val lastUsed: Long = 0,
)