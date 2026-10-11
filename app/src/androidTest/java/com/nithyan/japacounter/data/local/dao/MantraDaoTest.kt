package com.nithyan.japacounter.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.japacounter.data.local.database.JapaDatabase
import com.nithyan.japacounter.data.local.entity.MantraEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MantraDaoTest {

    private lateinit var database: JapaDatabase
    private lateinit var mantraDao: MantraDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            JapaDatabase::class.java
        ).allowMainThreadQueries().build()
        mantraDao = database.mantraDao
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertMantra_and_getAllMantras() = runTest {
        // Arrange
        val mantra1 = MantraEntity(name = "Om", text = "Om", targetCount = 108, createdAt = 100L)
        val mantra2 = MantraEntity(name = "Om Namah Shivaya", text = "Om Namah Shivaya", targetCount = 1000, isFavorite = true, createdAt = 200L)

        // Act
        mantraDao.insertMantra(mantra1)
        mantraDao.insertMantra(mantra2)

        val allMantras = mantraDao.getAllMantras().first()

        // Assert - Notice the expected order: isFavorite DESC, then createdAt DESC
        assertEquals(2, allMantras.size)
        assertEquals("Om Namah Shivaya", allMantras[0].name) // Favorite comes first
        assertEquals("Om", allMantras[1].name)
    }

    @Test
    fun getMantraById_returnsCorrectMantra() = runTest {
        // Arrange
        val mantra = MantraEntity(name = "Om", text = "Om", targetCount = 108)
        val id = mantraDao.insertMantra(mantra)

        // Act
        val retrievedMantra = mantraDao.getMantraById(id).first()

        // Assert
        assertEquals("Om", retrievedMantra?.name)
        assertEquals(id, retrievedMantra?.id)
    }

    @Test
    fun getMantraById_whenIdDoesNotExist_returnsNull() = runTest {
        // Act
        val retrievedMantra = mantraDao.getMantraById(999L).first()

        // Assert
        assertNull(retrievedMantra)
    }

    @Test
    fun updateMantra_updatesCorrectly() = runTest {
        // Arrange
        val mantra = MantraEntity(name = "Om", text = "Om", targetCount = 108)
        val id = mantraDao.insertMantra(mantra)
        val insertedMantra = mantraDao.getMantraById(id).first()!!

        // Act
        val updatedMantra = insertedMantra.copy(targetCount = 1000, isFavorite = true)
        mantraDao.updateMantra(updatedMantra)
        val retrievedMantra = mantraDao.getMantraById(id).first()

        // Assert
        assertEquals(1000, retrievedMantra?.targetCount)
        assertTrue(retrievedMantra?.isFavorite == true)
    }

    @Test
    fun deleteMantra_deletesCorrectly() = runTest {
        // Arrange
        val mantra = MantraEntity(name = "Om", text = "Om", targetCount = 108)
        val id = mantraDao.insertMantra(mantra)
        val insertedMantra = mantraDao.getMantraById(id).first()!!

        // Act
        mantraDao.deleteMantra(insertedMantra)
        val retrievedMantra = mantraDao.getMantraById(id).first()
        val allMantras = mantraDao.getAllMantras().first()

        // Assert
        assertNull(retrievedMantra)
        assertTrue(allMantras.isEmpty())
    }
}
