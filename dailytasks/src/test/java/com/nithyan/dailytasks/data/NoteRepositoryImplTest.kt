package com.nithyan.dailytasks.data

import com.nithyan.dailytasks.data.local.dao.NoteDao
import com.nithyan.dailytasks.data.local.entity.NoteEntity
import com.nithyan.dailytasks.data.repository.NoteRepositoryImpl
import com.nithyan.dailytasks.domain.model.Note
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class NoteRepositoryImplTest {

    private val noteDao: NoteDao = mockk(relaxed = true)
    private lateinit var repository: NoteRepositoryImpl

    @Before
    fun setup() {
        repository = NoteRepositoryImpl(noteDao)
    }

    @Test
    fun `getNotes returns mapped domain notes`() = runTest {
        val entities = listOf(
            NoteEntity(id = "n1", title = "Idea 1", content = "Content 1", createdAt = 1000L, updatedAt = 1000L),
            NoteEntity(id = "n2", title = "Idea 2", content = "Content 2", createdAt = 2000L, updatedAt = 2000L)
        )
        every { noteDao.getAllNotes() } returns flowOf(entities)

        val result = repository.getNotes().first()

        assertEquals(2, result.size)
        assertEquals("Idea 1", result[0].title)
        assertEquals("Idea 2", result[1].title)
    }

    @Test
    fun `insertOrUpdateNote calls noteDao insert`() = runTest {
        val note = Note(id = "n1", title = "Shopping", content = "Buy milk")

        repository.insertOrUpdateNote(note)

        coVerify { noteDao.insertNote(match { it.id == "n1" && it.title == "Shopping" }) }
    }

    @Test
    fun `deleteNote calls noteDao deleteNoteById`() = runTest {
        repository.deleteNote("n1")

        coVerify { noteDao.deleteNoteById("n1") }
    }
}
