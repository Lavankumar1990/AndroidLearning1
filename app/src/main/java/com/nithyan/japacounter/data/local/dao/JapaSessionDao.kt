package com.nithyan.japacounter.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nithyan.japacounter.data.local.entity.JapaSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JapaSessionDao {
    @Query("SELECT * FROM japa_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<JapaSessionEntity>>

    @Query("SELECT * FROM japa_sessions WHERE startTime >= :startOfDay AND startTime <= :endOfDay ORDER BY startTime DESC")
    fun getSessionsForDay(startOfDay: Long, endOfDay: Long): Flow<List<JapaSessionEntity>>

    @Query("SELECT * FROM japa_sessions WHERE id = :id LIMIT 1")
    fun getSessionById(id: Long): Flow<JapaSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: JapaSessionEntity): Long

    @Delete
    suspend fun deleteSession(session: JapaSessionEntity)

    @Query("DELETE FROM japa_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)
}
