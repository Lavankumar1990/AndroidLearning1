package com.nithyan.dailytasks.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.dailytasks.data.local.AppDatabase
import com.nithyan.dailytasks.data.local.dao.NoteDao
import com.nithyan.dailytasks.data.local.dao.TaskDao
import com.nithyan.dailytasks.data.local.entity.NoteEntity
import com.nithyan.dailytasks.data.local.entity.TaskDayEntity
import com.nithyan.dailytasks.data.local.entity.TaskEntity
import com.nithyan.dailytasks.data.local.entity.TaskOccurrenceEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var taskDao: TaskDao
    private lateinit var noteDao: NoteDao

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        taskDao = database.taskDao()
        noteDao = database.noteDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndGetTask() = runBlocking {
        val task = TaskEntity(
            id = "task-1",
            title = "Morning Run",
            description = "5km",
            recurrenceType = "DAILY",
            startDate = "2026-03-01",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        taskDao.insertTask(task)

        val retrievedTask = taskDao.getTaskEntityById("task-1")
        assertNotNull(retrievedTask)
        assertEquals("Morning Run", retrievedTask?.title)
    }

    @Test
    fun insertAndGetTaskDays() = runBlocking {
        val task = TaskEntity(
            id = "task-weekly",
            title = "Workout",
            description = "Gym",
            recurrenceType = "SELECTED_DAYS",
            startDate = "2026-03-01",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        taskDao.insertTask(task)

        val taskDays = listOf(
            TaskDayEntity(taskId = "task-weekly", dayOfWeek = 1), // Monday
            TaskDayEntity(taskId = "task-weekly", dayOfWeek = 3), // Wednesday
            TaskDayEntity(taskId = "task-weekly", dayOfWeek = 5)  // Friday
        )
        taskDao.insertTaskDays(taskDays)

        val days = taskDao.getTaskDays("task-weekly")
        assertEquals(3, days.size)
        assertTrue(days.containsAll(listOf(1, 3, 5)))
    }

    @Test
    fun insertAndGetOccurrencesForDate() = runBlocking {
        val task = TaskEntity(
            id = "task-occ",
            title = "Daily Walk",
            description = "",
            recurrenceType = "DAILY",
            startDate = "2026-03-01",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        taskDao.insertTask(task)

        val occurrence = TaskOccurrenceEntity(
            id = "occ-1",
            taskId = "task-occ",
            occurrenceDate = "2026-03-01",
            status = "NOT_STARTED",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        taskDao.insertOccurrence(occurrence)

        val occurrences = taskDao.getOccurrencesForDate("2026-03-01").first()
        assertEquals(1, occurrences.size)
        assertEquals("occ-1", occurrences[0].id)
    }

    @Test
    fun insertAndSearchNotes() = runBlocking {
        val note = NoteEntity(
            id = "note-1",
            title = "Architecture Ideas",
            content = "Use MVI and Clean Architecture with Room",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        noteDao.insertNote(note)

        val searchResults = noteDao.searchNotes("MVI").first()
        assertEquals(1, searchResults.size)
        assertEquals("Architecture Ideas", searchResults[0].title)
    }
}
