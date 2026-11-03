package com.sek.bar.ai_notes.data.repository

import com.sek.bar.ai_notes.data.remote.dto.ApiError
import com.sek.bar.ai_notes.data.remote.dto.CreateNoteRequest
import com.sek.bar.ai_notes.data.remote.dto.CreateNoteResponse
import com.sek.bar.ai_notes.data.remote.dto.NoteDto
import com.sek.bar.ai_notes.data.remote.api.NotesApi
import com.sek.bar.ai_notes.core.result.AppResult
import com.sek.bar.ai_notes.core.result.ErrorCategory
import com.sek.bar.ai_notes.core.result.ErrorCode
import com.sek.bar.ai_notes.data.local.dao.NotesDao
import com.sek.bar.ai_notes.data.local.entity.NoteEntity
import com.sek.bar.ai_notes.data.local.mapper.toEntity
import com.sek.bar.ai_notes.data.remote.dto.GetAllNotesResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import java.io.IOException
import javax.inject.Inject
import kotlinx.serialization.json.Json

class NotesRepository @Inject constructor(
    private val api: NotesApi,
    private val notesDao: NotesDao
) {

    fun observeLocalNotes(): Flow<List<NoteEntity>> {
        return notesDao.getAllNotes()
    }

    suspend fun saveLocalNote(
        title: String,
        content: String
    ): Long {
        val note = NoteEntity(
            title = title,
            content = content
        )

        return notesDao.insertNote(note)
    }

    suspend fun getNotes(): AppResult<List<NoteDto>> {
        return try {
            val response = api.getNotes()

            if (response.isSuccessful) {
                val body = response.body()

                if (body == null) {
                    AppResult.Error(
                        errorCategory = ErrorCategory.SERVER,
                        errorCode = ErrorCode.INTERNAL_ERROR
                    )
                } else {
                    val notes = body.notes
                    notesDao.insertNotes(notes.map { it.toEntity() })

                    AppResult.Success(notes)
                }
            } else {
                val backendCode = response.errorBody()
                    ?.string()
                    ?.let(::extractErrorCode)

                mapHttpError(
                    httpCode = response.code(),
                    backendErrorCode = backendCode
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            mapNetworkException(e)
        }
    }

    suspend fun createNote(
        title: String,
        content: String
    ): AppResult<CreateNoteResponse> {
        return try {
            val response = api.createNote(
                CreateNoteRequest(
                    title = title,
                    content = content
                )
            )

            if (response.isSuccessful) {
                val body = response.body()

                return if (body != null)
                    AppResult.Success(body)
                else
                    AppResult.Error(
                    errorCategory = ErrorCategory.SERVER,
                    errorCode = ErrorCode.INTERNAL_ERROR
                )
            } else {
                val backendCode = response.errorBody()
                    ?.string()
                    ?.let(::extractErrorCode)

                mapHttpError(
                    httpCode = response.code(),
                    backendErrorCode = backendCode
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            mapNetworkException(e)
        }
    }

    private fun extractErrorCode(body: String): String? {
        return try {
            Json {
                ignoreUnknownKeys = true
            }.decodeFromString<ApiError>(body).code
        } catch (e: SerializationException) {
            null
        }
    }
}
