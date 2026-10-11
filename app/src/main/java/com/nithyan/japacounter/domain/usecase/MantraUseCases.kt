package com.nithyan.japacounter.domain.usecase

import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.repository.MantraRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllMantrasUseCase @Inject constructor(
    private val repository: MantraRepository
) {
    operator fun invoke(): Flow<List<Mantra>> {
        return repository.getAllMantras()
    }
}

class GetMantraUseCase @Inject constructor(
    private val repository: MantraRepository
) {
    operator fun invoke(id: Long): Flow<Mantra?> {
        return repository.getMantraById(id)
    }
}

class AddMantraUseCase @Inject constructor(
    private val repository: MantraRepository
) {
    suspend operator fun invoke(mantra: Mantra): Long {
        if (mantra.name.isBlank()) {
            throw IllegalArgumentException("Mantra name cannot be empty")
        }
        if (mantra.targetCount <= 0) {
            throw IllegalArgumentException("Target count must be greater than 0")
        }
        return repository.insertMantra(mantra)
    }
}

class UpdateMantraUseCase @Inject constructor(
    private val repository: MantraRepository
) {
    suspend operator fun invoke(mantra: Mantra) {
        if (mantra.name.isBlank()) {
            throw IllegalArgumentException("Mantra name cannot be empty")
        }
        if (mantra.targetCount <= 0) {
            throw IllegalArgumentException("Target count must be greater than 0")
        }
        repository.updateMantra(mantra.copy(updatedAt = System.currentTimeMillis()))
    }
}

class DeleteMantraUseCase @Inject constructor(
    private val repository: MantraRepository
) {
    suspend operator fun invoke(mantra: Mantra) {
        repository.deleteMantra(mantra)
    }
}
