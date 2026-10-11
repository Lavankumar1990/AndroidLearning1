package com.nithyan.japacounter.data.mapper

import com.nithyan.japacounter.data.local.entity.MantraEntity
import com.nithyan.japacounter.domain.model.Mantra
import org.junit.Assert.assertEquals
import org.junit.Test

class MantraMapperTest {

    @Test
    fun `MantraEntity toDomainModel maps all fields correctly`() {
        // Arrange
        val entity = MantraEntity(
            id = 1L,
            name = "Om Namah Shivaya",
            text = "Om Namah Shivaya",
            targetCount = 10800,
            malaSize = 108,
            isFavorite = true,
            createdAt = 1000L,
            updatedAt = 2000L
        )

        // Act
        val model = entity.toDomainModel()

        // Assert
        assertEquals(entity.id, model.id)
        assertEquals(entity.name, model.name)
        assertEquals(entity.text, model.text)
        assertEquals(entity.targetCount, model.targetCount)
        assertEquals(entity.malaSize, model.malaSize)
        assertEquals(entity.isFavorite, model.isFavorite)
        assertEquals(entity.createdAt, model.createdAt)
        assertEquals(entity.updatedAt, model.updatedAt)
    }

    @Test
    fun `Mantra toEntity maps all fields correctly`() {
        // Arrange
        val model = Mantra(
            id = 2L,
            name = "Om",
            text = "Om",
            targetCount = 1000,
            malaSize = 54,
            isFavorite = false,
            createdAt = 3000L,
            updatedAt = 4000L
        )

        // Act
        val entity = model.toEntity()

        // Assert
        assertEquals(model.id, entity.id)
        assertEquals(model.name, entity.name)
        assertEquals(model.text, entity.text)
        assertEquals(model.targetCount, entity.targetCount)
        assertEquals(model.malaSize, entity.malaSize)
        assertEquals(model.isFavorite, entity.isFavorite)
        assertEquals(model.createdAt, entity.createdAt)
        assertEquals(model.updatedAt, entity.updatedAt)
    }
}
