package com.nithyan.japacounter.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nithyan.japacounter.data.local.entity.MantraEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MantraDao {
    @Query("SELECT * FROM mantras ORDER BY isFavorite DESC, createdAt DESC")
    fun getAllMantras(): Flow<List<MantraEntity>>

    @Query("SELECT * FROM mantras WHERE id = :id")
    fun getMantraById(id: Long): Flow<MantraEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMantra(mantra: MantraEntity): Long

    @Update
    suspend fun updateMantra(mantra: MantraEntity)

    @Delete
    suspend fun deleteMantra(mantra: MantraEntity)
}
