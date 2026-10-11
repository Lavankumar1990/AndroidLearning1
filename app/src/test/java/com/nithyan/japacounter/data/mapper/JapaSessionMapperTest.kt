package com.nithyan.japacounter.data.mapper

import com.nithyan.japacounter.data.local.entity.JapaSessionEntity
import com.nithyan.japacounter.domain.model.JapaSession
import org.junit.Assert.assertEquals
import org.junit.Test

class JapaSessionMapperTest {

    @Test
    fun `JapaSessionEntity toDomainModel maps all fields correctly`() {
        // Arrange
        val entity = JapaSessionEntity(
            id = 1L,
            mantraId = 2L,
            startTime = 1000L,
            endTime = 2000L,
            repetitionCount = 108,
            malaCount = 1,
            duration = 1000L
        )

        // Act
        val model = entity.toDomainModel()

        // Assert
        assertEquals(entity.id, model.id)
        assertEquals(entity.mantraId, model.mantraId)
        assertEquals(entity.startTime, model.startTime)
        assertEquals(entity.endTime, model.endTime)
        assertEquals(entity.repetitionCount, model.repetitionCount)
        assertEquals(entity.malaCount, model.malaCount)
        assertEquals(entity.duration, model.duration)
    }

    @Test
    fun `JapaSession toEntity maps all fields correctly`() {
        // Arrange
        val model = JapaSession(
            id = 3L,
            mantraId = 4L,
            startTime = 3000L,
            endTime = 5000L,
            repetitionCount = 540,
            malaCount = 5,
            duration = 2000L
        )

        // Act
        val entity = model.toEntity()

        // Assert
        assertEquals(model.id, entity.id)
        assertEquals(model.mantraId, entity.mantraId)
        assertEquals(model.startTime, entity.startTime)
        assertEquals(model.endTime, entity.endTime)
        assertEquals(model.repetitionCount, entity.repetitionCount)
        assertEquals(model.malaCount, entity.malaCount)
        assertEquals(model.duration, entity.duration)
    }
}
