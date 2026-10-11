package com.nithyan.japacounter.domain.repository

import com.nithyan.japacounter.domain.model.Mantra
import kotlinx.coroutines.flow.Flow

interface MantraRepository {
    fun getAllMantras(): Flow<List<Mantra>>
    fun getMantraById(id: Long): Flow<Mantra?>
    suspend fun insertMantra(mantra: Mantra): Long
    suspend fun updateMantra(mantra: Mantra)
    suspend fun deleteMantra(mantra: Mantra)
}
