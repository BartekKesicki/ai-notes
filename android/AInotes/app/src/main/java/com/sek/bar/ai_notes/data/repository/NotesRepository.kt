package com.sek.bar.ai_notes.data.repository

import com.sek.bar.ai_notes.data.remote.dto.ApiError
import com.sek.bar.ai_notes.data.remote.dto.CreateNoteRequest
import com.sek.bar.ai_notes.data.remote.dto.CreateNoteResponse
import com.sek.bar.ai_notes.data.remote.dto.NoteDto
import com.sek.bar.ai_notes.data.remote.api.NotesApi
import com.sek.bar.ai_notes.core.result.AppResult
import com.sek.bar.ai_notes.core.result.ErrorCategory
import com.sek.bar.ai_notes.core.result.ErrorCode
import com.sek.bar.ai_notes.core.result.SyncResult
import com.sek.bar.ai_notes.data.local.dao.NotesDao
import com.sek.bar.ai_notes.data.local.entity.NoteEntity
import com.sek.bar.ai_notes.data.local.entity.SyncStatus
import com.sek.bar.ai_notes.data.local.mapper.toEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import java.io.IOException
import javax.inject.Inject
import kotlinx.serialization.json.Json

class NotesRepository @Inject constructor(
    private val api: NotesApi,
    private val notesDao: NotesDao,
) {

    private val syncMutex = Mutex()

    fun observeLocalNotes(): Flow<List<NoteEntity>> {
        return notesDao.getAllNotes()
    }

    suspend fun createLocalNote(
        title: String,
        content: String
    ) {
        notesDao.insertNote(
            NoteEntity(
                title = title,
                content = content,
                syncStatus = SyncStatus.PENDING
            )
        )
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
                    saveRemoteNotes(notes)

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
    ): AppResult<Unit> {
        return try {
            createLocalNote(title = title, content = content)

            AppResult.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppResult.Error(
                errorCategory = ErrorCategory.LOCAL,
                errorCode = ErrorCode.INTERNAL_ERROR
            )
        }
    }

    suspend fun syncPendingNotes(): SyncResult {
        syncMutex.withLock {
            try {
                val pendingNotes = notesDao.getUnsyncedNotes()

                var syncedCount = 0
                var transientErrorCount = 0
                var permanentErrorCount = 0

                for (note in pendingNotes) {
                    when (
                        val result = createRemoteNote(
                            title = note.title,
                            content = note.content
                        )
                    ) {
                        is AppResult.Success -> {
                            notesDao.markNoteSynced(
                                localId = note.localId,
                                serverId = result.result.id
                            )
                            syncedCount++
                        }

                        is AppResult.Error -> {
                            when (result.errorCategory) {
                                ErrorCategory.NETWORK, ErrorCategory.SERVER -> {
                                    notesDao.markNoteRetryableError(note.localId)
                                    transientErrorCount++
                                }
                                ErrorCategory.UNAUTHORIZED -> {
                                    return SyncResult.AuthError
                                }
                                ErrorCategory.CONFLICT, ErrorCategory.VALIDATION -> {
                                    notesDao.markNotePermanentError(note.localId)
                                    permanentErrorCount++
                                }
                                ErrorCategory.LOCAL, ErrorCategory.UNKNOWN -> {
                                    notesDao.markNoteRetryableError(note.localId)
                                    transientErrorCount++
                                }
                            }
                        }
                    }
                }

                return when {
                    transientErrorCount == 0 && permanentErrorCount == 0 ->
                        SyncResult.Completed(syncedCount)

                    else ->
                        SyncResult.CompletedWithErrors(
                            syncedCount = syncedCount,
                            transientErrorCount = transientErrorCount,
                            permanentErrorCount = permanentErrorCount
                        )
                }
            } catch (c: CancellationException) {
                throw c
            } catch (e: Exception) {
                return SyncResult.UnexpectedError
            }
        }
    }

    private suspend fun saveRemoteNotes(remoteNotes: List<NoteDto>) {
        remoteNotes.forEach { dto ->
            val serverId = dto.id ?: return@forEach
            val existing = notesDao.getNoteByServerId(serverId)

            if (existing == null) {
                notesDao.insertNote(
                    dto.toEntity().copy(
                        syncStatus = SyncStatus.SYNCED
                    )
                )
            } else {
                notesDao.insertNote(
                    existing.copy(
                        title = dto.title,
                        content = dto.content,
                        syncStatus = SyncStatus.SYNCED
                    )
                )
            }
        }
    }

    private suspend fun createRemoteNote(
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

                if (body != null) {
                    AppResult.Success(body)
                } else {
                    AppResult.Error(
                        errorCategory = ErrorCategory.SERVER,
                        errorCode = ErrorCode.INTERNAL_ERROR
                    )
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
