package com.nithyan.japacounter.data.mapper

import com.nithyan.japacounter.data.local.entity.SadhanaRecordEntity
import com.nithyan.japacounter.data.local.entity.SadhanaTaskEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class SadhanaMapperTest {

    @Test
    fun taskEntityToDomainAndBackMatches() {
        val entity = SadhanaTaskEntity(
            id = 1L,
            title = "Bhagavad Gita Reading",
            description = "Read 1 Chapter daily",
            targetValue = 1,
            unit = "Yes/No",
            category = "Reading",
            isArchived = false,
            createdAt = 1000L
        )

        val domain = entity.toDomainModel()

        assertEquals(1L, domain.id)
        assertEquals("Bhagavad Gita Reading", domain.title)
        assertEquals("Read 1 Chapter daily", domain.description)
        assertEquals(1, domain.targetValue)
        assertEquals("Yes/No", domain.unit)
        assertEquals("Reading", domain.category)
        assertEquals(false, domain.isArchived)

        val convertedEntity = domain.toEntity()
        assertEquals(entity, convertedEntity)
    }

    @Test
    fun recordEntityToDomainAndBackMatches() {
        val entity = SadhanaRecordEntity(
            id = 5L,
            sadhanaTaskId = 1L,
            date = "2025-02-24",
            isCompleted = true,
            achievedValue = 1,
            notes = "Done in morning",
            updatedAt = 2000L
        )

        val domain = entity.toDomainModel()

        assertEquals(5L, domain.id)
        assertEquals(1L, domain.sadhanaTaskId)
        assertEquals("2025-02-24", domain.date)
        assertEquals(true, domain.isCompleted)
        assertEquals(1, domain.achievedValue)
        assertEquals("Done in morning", domain.notes)

        val convertedEntity = domain.toEntity()
        assertEquals(entity, convertedEntity)
    }
}
