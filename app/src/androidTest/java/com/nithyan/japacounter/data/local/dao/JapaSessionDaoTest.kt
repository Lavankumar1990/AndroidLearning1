package com.nithyan.japacounter.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.japacounter.data.local.database.JapaDatabase
import com.nithyan.japacounter.data.local.entity.JapaSessionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JapaSessionDaoTest {

    private lateinit var database: JapaDatabase
    private lateinit var japaSessionDao: JapaSessionDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            JapaDatabase::class.java
        ).allowMainThreadQueries().build()
        japaSessionDao = database.japaSessionDao
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertSession_and_getAllSessions() = runTest {
        // Arrange
        val session1 = JapaSessionEntity(mantraId = 1, startTime = 1000L, endTime = 2000L, repetitionCount = 108, malaCount = 1, duration = 1000L)
        val session2 = JapaSessionEntity(mantraId = 1, startTime = 3000L, endTime = 4000L, repetitionCount = 54, malaCount = 0, duration = 1000L)

        // Act
        japaSessionDao.insertSession(session1)
        japaSessionDao.insertSession(session2)

        val allSessions = japaSessionDao.getAllSessions().first()

        // Assert - Notice the expected order: startTime DESC
        assertEquals(2, allSessions.size)
        assertEquals(3000L, allSessions[0].startTime)
        assertEquals(1000L, allSessions[1].startTime)
    }

    @Test
    fun getSessionsForDay_returnsSessionsWithinRange() = runTest {
        // Arrange
        val session1 = JapaSessionEntity(mantraId = 1, startTime = 1000L, endTime = 2000L, repetitionCount = 108, malaCount = 1, duration = 1000L)
        val session2 = JapaSessionEntity(mantraId = 1, startTime = 5000L, endTime = 6000L, repetitionCount = 54, malaCount = 0, duration = 1000L)
        val session3 = JapaSessionEntity(mantraId = 1, startTime = 15000L, endTime = 16000L, repetitionCount = 21, malaCount = 0, duration = 1000L)

        japaSessionDao.insertSession(session1)
        japaSessionDao.insertSession(session2)
        japaSessionDao.insertSession(session3)

        // Act - Query range [2000L, 10000L]
        val sessionsInDay = japaSessionDao.getSessionsForDay(2000L, 10000L).first()

        // Assert
        assertEquals(1, sessionsInDay.size)
        assertEquals(5000L, sessionsInDay[0].startTime)
    }

    @Test
    fun deleteSession_deletesCorrectly() = runTest {
        // Arrange
        val session = JapaSessionEntity(mantraId = 1, startTime = 1000L, endTime = 2000L, repetitionCount = 108, malaCount = 1, duration = 1000L)
        val id = japaSessionDao.insertSession(session)
        val insertedSession = japaSessionDao.getAllSessions().first().first()

        // Act
        japaSessionDao.deleteSession(insertedSession)
        val allSessions = japaSessionDao.getAllSessions().first()

        // Assert
        assertTrue(allSessions.isEmpty())
    }
}
