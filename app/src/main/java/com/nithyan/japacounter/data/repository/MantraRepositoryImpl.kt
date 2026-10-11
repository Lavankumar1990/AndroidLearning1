package com.nithyan.japacounter.data.repository

import com.nithyan.japacounter.data.local.dao.MantraDao
import com.nithyan.japacounter.data.mapper.toDomainModel
import com.nithyan.japacounter.data.mapper.toEntity
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.repository.MantraRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MantraRepositoryImpl @Inject constructor(
    private val dao: MantraDao
) : MantraRepository {

    override fun getAllMantras(): Flow<List<Mantra>> {
        return dao.getAllMantras().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getMantraById(id: Long): Flow<Mantra?> {
        return dao.getMantraById(id).map { it?.toDomainModel() }
    }

    override suspend fun insertMantra(mantra: Mantra): Long {
        return dao.insertMantra(mantra.toEntity())
    }

    override suspend fun updateMantra(mantra: Mantra) {
        dao.updateMantra(mantra.toEntity())
    }

    override suspend fun deleteMantra(mantra: Mantra) {
        dao.deleteMantra(mantra.toEntity())
    }
}
