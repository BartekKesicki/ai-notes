package com.sek.bar.ai_notes

import com.sek.bar.ai_notes.core.result.AppResult
import com.sek.bar.ai_notes.core.result.ErrorCategory
import com.sek.bar.ai_notes.core.result.ErrorCode
import com.sek.bar.ai_notes.core.result.SyncResult
import com.sek.bar.ai_notes.data.local.dao.NotesDao
import com.sek.bar.ai_notes.data.local.entity.NoteEntity
import com.sek.bar.ai_notes.data.local.entity.SyncStatus
import com.sek.bar.ai_notes.data.local.mapper.toEntity
import com.sek.bar.ai_notes.data.remote.api.NotesApi
import com.sek.bar.ai_notes.data.remote.dto.CreateNoteRequest
import com.sek.bar.ai_notes.data.remote.dto.CreateNoteResponse
import com.sek.bar.ai_notes.data.remote.dto.GetAllNotesResponse
import com.sek.bar.ai_notes.data.remote.dto.NoteDto
import com.sek.bar.ai_notes.data.repository.NotesRepository
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.fail
import org.mockito.Mockito.never
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.whenever
import retrofit2.Response
import kotlin.coroutines.cancellation.CancellationException


class NotesRepositoryTest {

    private val api: NotesApi = mock()
    private val notesDao: NotesDao = mock()
    private val repository = NotesRepository(api = api, notesDao = notesDao)

    @Test
    fun `createLocalNote inserts unsynced note into dao`() = runTest {
        val title = "Offline note"
        val content = "Created without network"

        repository.createLocalNote(title, content)

        verify(notesDao).insertNote(
            argThat { note ->
                note.serverId == null &&
                        note.title == title &&
                        note.content == content &&
                        note.syncStatus == SyncStatus.PENDING
            }
        )
    }

    @Test
    fun `getNotes saves API notes to local database when response succeeds`() = runTest {
        // Arrange
        val notes = listOf(
            NoteDto(
                id = 1L,
                title = "First note",
                content = "First content"
            ),
            NoteDto(
                id = 2L,
                title = "Second note",
                content = "Second content"
            )
        )

        whenever(api.getNotes()).thenReturn(
            Response.success(GetAllNotesResponse(notes = notes))
        )
        whenever(notesDao.getNoteByServerId(1L))
            .thenReturn(null)

        whenever(notesDao.getNoteByServerId(2L))
            .thenReturn(null)

        whenever(notesDao.insertNote(any()))
            .thenReturn(1L)

        // Act
        val result = repository.getNotes()

        // Assert
        assertEquals(AppResult.Success(notes), result)

        verify(notesDao).getNoteByServerId(1L)
        verify(notesDao).getNoteByServerId(2L)

        verify(notesDao).insertNote(
            notes[0].toEntity().copy(
                syncStatus = SyncStatus.SYNCED
            )
        )

        verify(notesDao).insertNote(
            notes[1].toEntity().copy(
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    @Test
    fun `observeLocalNotes returns flow from dao`() = runTest {
        // Arrange
        val notes = listOf(
            NoteEntity(
                localId = 1L,
                title = "First note",
                content = "First content"
            ),
            NoteEntity(
                localId = 2L,
                title = "Second note",
                content = "Second content"
            )
        )
        val notesFlow = flowOf(notes)

        whenever(notesDao.getAllNotes()).thenReturn(notesFlow)

        // Act
        val result = repository.observeLocalNotes()

        // Assert
        assertEquals(notes, result.first())
        verify(notesDao).getAllNotes()
    }

    @Test
    fun `createNote saves note locally and returns Success`() = runTest {
        // Arrange
        val title = "Test note"
        val content = "Test content"

        // Act
        val result = repository.createNote(
            title = title,
            content = content
        )

        // Assert
        assertEquals(AppResult.Success(Unit), result)

        verify(notesDao).insertNote(
            argThat {
                serverId == null &&
                        this.title == title &&
                        this.content == content &&
                        syncStatus == SyncStatus.PENDING
            }
        )

        verify(api, never()).createNote(any())
    }

    @Test
    fun `getNotes returns notes when API responds successfully`() = runTest {
        // Arrange
        val notes = listOf(
            NoteDto(
                id = 1L,
                title = "First note",
                content = "First content"
            ),
            NoteDto(
                id = 2L,
                title = "Second note",
                content = "Second content"
            )
        )

        whenever(api.getNotes()).thenReturn(
            Response.success(
                GetAllNotesResponse(notes = notes)
            )
        )

        whenever(notesDao.getNoteByServerId(1L))
            .thenReturn(null)

        whenever(notesDao.getNoteByServerId(2L))
            .thenReturn(null)

        whenever(notesDao.insertNote(any()))
            .thenReturn(1L)

        // Act
        val result = repository.getNotes()

        // Assert
        assertEquals(AppResult.Success(notes), result)

        verify(notesDao).getNoteByServerId(1L)
        verify(notesDao).getNoteByServerId(2L)

        verify(notesDao).insertNote(
            notes[0].toEntity().copy(
                syncStatus = SyncStatus.SYNCED
            )
        )

        verify(notesDao).insertNote(
            notes[1].toEntity().copy(
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    @Test
    fun `getNotes maps successful response with empty body to server error`() = runTest {
        // Arrange
        whenever(api.getNotes()).thenReturn(
            Response.success<GetAllNotesResponse>(200, null)
        )

        // Act
        val result = repository.getNotes()

        // Assert
        assertEquals(
            AppResult.Error(
                errorCategory = ErrorCategory.SERVER,
                errorCode = ErrorCode.INTERNAL_ERROR
            ),
            result
        )
    }

    @Test
    fun `sync notes when it is saved to server`() = runTest {
        // Arrange

        val serverId = 123L
        val note = NoteEntity(
            localId = 1L,
            title = "Test note",
            content = "Test content",
            syncStatus = SyncStatus.PENDING
        )
        val response = CreateNoteResponse(id = serverId)

        whenever(notesDao.getUnsyncedNotes())
            .thenReturn(listOf(note))
        whenever(
            api.createNote(
                CreateNoteRequest(
                    title = note.title,
                    content = note.content
                )
            )
        ).thenReturn(
            Response.success(201, response)
        )


        // Act
        val result = repository.syncPendingNotes()

        // Assert
        assertEquals(
            SyncResult.Completed(syncedCount = 1),
            result
        )
        verify(notesDao).markNoteSynced(
            localId = note.localId,
            serverId = serverId
        )
    }

    @Test
    fun `sync notes when server returns transient error`() = runTest {
        // Arrange
        val note = NoteEntity(
            localId = 1L,
            title = "Test note",
            content = "Test content",
            syncStatus = SyncStatus.PENDING
        )

        whenever(notesDao.getUnsyncedNotes())
            .thenReturn(listOf(note))

        whenever(
            api.createNote(
                CreateNoteRequest(
                    title = note.title,
                    content = note.content
                )
            )
        ).thenReturn(
            Response.error(
                500,
                "Server error".toResponseBody()
            )
        )

        // Act
        val result = repository.syncPendingNotes()

        // Assert
        assertEquals(
            SyncResult.CompletedWithErrors(
                syncedCount = 0,
                transientErrorCount = 1,
                permanentErrorCount = 0
            ),
            result
        )

        verify(notesDao).markNoteRetryableError(note.localId)
        verify(notesDao, never()).markNoteSynced(
            any(),
            any()
        )
    }

    @Test
    fun `sync notes when server returns unauthorized error`() = runTest {
        // Arrange
        val note = NoteEntity(
            localId = 1L,
            title = "Test note",
            content = "Test content",
            syncStatus = SyncStatus.PENDING
        )

        whenever(notesDao.getUnsyncedNotes())
            .thenReturn(listOf(note))

        whenever(
            api.createNote(
                CreateNoteRequest(
                    title = note.title,
                    content = note.content
                )
            )
        ).thenReturn(
            Response.error(
                401,
                "Unauthorized".toResponseBody()
            )
        )

        // Act
        val result = repository.syncPendingNotes()

        // Assert
        assertEquals(
            SyncResult.AuthError,
            result
        )

        verify(notesDao, never()).markNoteSynced(
            any(),
            any()
        )
    }

    @Test
    fun `sync notes when server returns permanent error`() = runTest {
        // Arrange
        val note = NoteEntity(
            localId = 1L,
            title = "Test note",
            content = "Test content",
            syncStatus = SyncStatus.PENDING
        )

        whenever(notesDao.getUnsyncedNotes())
            .thenReturn(listOf(note))

        whenever(
            api.createNote(
                CreateNoteRequest(
                    title = note.title,
                    content = note.content
                )
            )
        ).thenReturn(
            Response.error(
                400,
                "Bad request".toResponseBody()
            )
        )

        // Act
        val result = repository.syncPendingNotes()

        // Assert
        assertEquals(
            SyncResult.CompletedWithErrors(
                syncedCount = 0,
                transientErrorCount = 0,
                permanentErrorCount = 1
            ),
            result
        )

        verify(notesDao).markNotePermanentError(note.localId)
        verify(notesDao, never()).markNoteSynced(
            any(),
            any()
        )
    }

    @Test
    fun `sync notes when some notes fail`() = runTest {
        // Arrange
        val note1 = NoteEntity(
            localId = 1L,
            title = "Note 1",
            content = "Content 1",
            syncStatus = SyncStatus.PENDING
        )
        val note2 = NoteEntity(
            localId = 2L,
            title = "Note 2",
            content = "Content 2",
            syncStatus = SyncStatus.PENDING
        )
        val note3 = NoteEntity(
            localId = 3L,
            title = "Note 3",
            content = "Content 3",
            syncStatus = SyncStatus.PENDING
        )

        whenever(notesDao.getUnsyncedNotes())
            .thenReturn(listOf(note1, note2, note3))

        whenever(api.createNote(any()))
            .thenReturn(Response.success(201, CreateNoteResponse(id = 101L)))
            .thenReturn(Response.error(500, "Server error".toResponseBody()))
            .thenReturn(Response.success(201, CreateNoteResponse(id = 103L)))

        // Act
        val result = repository.syncPendingNotes()

        // Assert
        assertEquals(
            SyncResult.CompletedWithErrors(
                syncedCount = 2,
                transientErrorCount = 1,
                permanentErrorCount = 0
            ),
            result
        )

        verify(notesDao).markNoteSynced(note1.localId, 101L)
        verify(notesDao).markNoteRetryableError(note2.localId)
        verify(notesDao).markNoteSynced(note3.localId, 103L)
    }

    @Test
    fun `sync notes when there are no pending notes`() = runTest {
        // Arrange
        whenever(notesDao.getUnsyncedNotes())
            .thenReturn(emptyList())

        // Act
        val result = repository.syncPendingNotes()

        // Assert
        assertEquals(
            SyncResult.Completed(syncedCount = 0),
            result
        )

        verify(api, never()).createNote(any())
    }
}