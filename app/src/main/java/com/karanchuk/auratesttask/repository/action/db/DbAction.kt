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
    @PrimaryKey(autoGenerate = true) val id: Int,
    val apiType: String,
    val domainType: String,
    val enabled: Boolean,
    val priority: Int,
    val validDays: List<DayOfWeek>,
    val coolDownDurationMs: Long,
    val lastUsedTimestampMs: Long,
)