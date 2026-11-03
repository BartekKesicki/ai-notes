package com.sek.bar.ai_notes

import com.sek.bar.ai_notes.core.result.AppResult
import com.sek.bar.ai_notes.core.result.ErrorCategory
import com.sek.bar.ai_notes.core.result.ErrorCode
import com.sek.bar.ai_notes.data.local.dao.NotesDao
import com.sek.bar.ai_notes.data.local.entity.NoteEntity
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
import org.mockito.kotlin.whenever
import retrofit2.Response


class NotesRepositoryTest {

    private val api: NotesApi = mock()
    private val notesDao: NotesDao = mock()
    private val repository = NotesRepository(api = api, notesDao = notesDao)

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

        // Act
        val result = repository.getNotes()

        // Assert
        assertEquals(AppResult.Success(notes), result)

        verify(notesDao).insertNotes(
            notes.map { it.toEntity() }
        )
    }

    @Test
    fun `observeLocalNotes returns flow from dao`() = runTest {
        // Arrange
        val notes = listOf(
            NoteEntity(
                id = 1L,
                title = "First note",
                content = "First content"
            ),
            NoteEntity(
                id = 2L,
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
    fun `saveLocalNote inserts note into dao and returns generated id`() = runTest {
        // Arrange
        val note = NoteEntity(
            title = "Local note",
            content = "Saved locally"
        )

        whenever(
            notesDao.insertNote(
                NoteEntity(
                    title = "Local note",
                    content = "Saved locally"
                )
            )
        ).thenReturn(42L)

        // Act
        val result = repository.saveLocalNote(
            title = "Local note",
            content = "Saved locally"
        )

        // Assert
        assertEquals(42L, result)
        verify(notesDao).insertNote(note)
    }

    @Test
    fun `createNote returns Success when API responds with created note`() = runTest {
        // Arrange
        val expected = CreateNoteResponse(id = 42L)

        whenever(
            api.createNote(
                CreateNoteRequest(
                    title = "Test note",
                    content = "Test content"
                )
            )
        ).thenReturn(
            Response.success(201, expected)
        )

        // Act
        val result = repository.createNote(
            title = "Test note",
            content = "Test content"
        )

        // Assert
        assertEquals(AppResult.Success(expected), result)
    }

    @Test
    fun `createNote maps version conflict to AppResult Error`() = runTest {
        // Arrange
        val errorBody = """
        {
            "code": "NOTE_VERSION_CONFLICT",
            "message": "Note has changed"
        }
    """.trimIndent()

        whenever(
            api.createNote(
                CreateNoteRequest(
                    title = "Test note",
                    content = "Test content"
                )
            )
        ).thenReturn(
            Response.error(
                409,
                errorBody.toResponseBody("application/json".toMediaType())
            )
        )

        // Act
        val result = repository.createNote(
            title = "Test note",
            content = "Test content"
        )

        // Assert
        assertEquals(
            AppResult.Error(
                errorCategory = ErrorCategory.CONFLICT,
                errorCode = ErrorCode.NOTE_VERSION_CONFLICT
            ),
            result
        )
    }

    @Test
    fun `createNote maps IOException to network error`() = runTest {
        // Arrange
        whenever(
            api.createNote(
                CreateNoteRequest(
                    title = "Test note",
                    content = "Test content"
                )
            )
        ).thenAnswer {
            throw java.io.IOException("Connection failed")
        }

        // Act
        val result = repository.createNote(
            title = "Test note",
            content = "Test content"
        )

        // Assert
        assertEquals(
            AppResult.Error(
                errorCategory = ErrorCategory.NETWORK,
                errorCode = ErrorCode.UNKNOWN
            ),
            result
        )
    }

    @Test
    fun `createNote maps successful response with empty body to server error`() = runTest {
        // Arrange
        whenever(
            api.createNote(
                CreateNoteRequest(
                    title = "Test note",
                    content = "Test content"
                )
            )
        ).thenReturn(
            Response.success<CreateNoteResponse>(201, null)
        )

        // Act
        val result = repository.createNote(
            title = "Test note",
            content = "Test content"
        )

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
    fun `createNote rethrows cancellation exception`() = runTest {
        // Arrange
        whenever(
            api.createNote(
                CreateNoteRequest(
                    title = "Test note",
                    content = "Test content"
                )
            )
        ).thenAnswer {
            throw kotlinx.coroutines.CancellationException("Test cancellation")
        }

        // Act + Assert
        org.junit.Assert.assertThrows(
            kotlinx.coroutines.CancellationException::class.java
        ) {
            kotlinx.coroutines.runBlocking {
                repository.createNote(
                    title = "Test note",
                    content = "Test content"
                )
            }
        }
    }

    @Test
    fun `getNotes returns notes when API responds successfully`() = runTest {
        // Arrange
        val notes = listOf(
            NoteDto(
                id = 1L,
                title = "First note",
                content = "First content",
            ),
            NoteDto(
                id = 2L,
                title = "Second note",
                content = "Second content",
            )
        )

        whenever(api.getNotes()).thenReturn(
            Response.success(
                GetAllNotesResponse(notes = notes)
            )
        )

        // Act
        val result = repository.getNotes()

        // Assert
        assertEquals(AppResult.Success(notes), result)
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
}