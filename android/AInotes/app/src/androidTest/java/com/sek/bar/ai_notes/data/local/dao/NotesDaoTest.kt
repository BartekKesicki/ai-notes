package com.sek.bar.ai_notes.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sek.bar.ai_notes.data.local.NotesDatabase
import com.sek.bar.ai_notes.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotesDaoTest {

    private lateinit var database: NotesDatabase
    private lateinit var dao: NotesDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NotesDatabase::class.java
        ).allowMainThreadQueries().build()

        dao = database.notesDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun getUnsyncedNotes_returnsOnlyUnsyncedNotes() = runTest {
        val unsyncedNote = NoteEntity(
            title = "Offline",
            content = "Not synced",
            isSynced = false
        )
        val syncedNote = NoteEntity(
            serverId = 42L,
            title = "Online",
            content = "Already synced",
            isSynced = true
        )

        dao.insertNote(unsyncedNote)
        dao.insertNote(syncedNote)

        val result = dao.getUnsyncedNotes()

        assertEquals(1, result.size)
        assertEquals("Offline", result.single().title)
        assertNull(result.single().serverId)
    }

    @Test
    fun insertNote_thenObserveAllNotes_returnsInsertedNote() = runTest {
        val note = NoteEntity(
            localId = 1L,
            title = "Room test",
            content = "Saved in memory"
        )

        val insertedId = dao.insertNote(note)
        val result = dao.getAllNotes().first()

        assertEquals(1, insertedId)
        assertEquals(
            listOf(note.copy(localId = insertedId)),
            result
        )
    }
}