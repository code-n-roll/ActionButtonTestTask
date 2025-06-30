package com.karanchuk.auratesttask.repository.action.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActions(dbActions: List<DbAction>)

    @Query("UPDATE action_table SET lastUsedTimestampMs = :lastUsed WHERE id = :id")
    suspend fun updateActionLastUsed(id: Int, lastUsed: Long)

    @Query("SELECT * FROM action_table")
    fun observeActions(): Flow<List<DbAction>>

    @Query("SELECT * FROM action_table")
    suspend fun getActions(): List<DbAction>
}