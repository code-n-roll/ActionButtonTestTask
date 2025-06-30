package com.karanchuk.auratesttask.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.karanchuk.auratesttask.repository.action.db.DbAction
import com.karanchuk.auratesttask.repository.action.db.ActionDao

@Database(
    entities = [
        DbAction::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun actionDao(): ActionDao
}