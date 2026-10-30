package com.sek.bar.ai_notes


import kotlinx.coroutines.CancellationException
import java.io.IOException
import javax.inject.Inject

class NotesRepository @Inject constructor(
    private val api: NotesApi
) {
    suspend fun getNotes(): AppResult<List<NoteDto>> {
        return try {
            val response = api.getNotes()

            if (response.isSuccessful) {
                val body = response.body()

                if (body != null) {
                    AppResult.Success<List<NoteDto>>(body.notes)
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
            println("NOTE REPO POST /notes: HTTP ${response.code()}, successful=${response.isSuccessful}")

            if (response.isSuccessful) {
                val body = response.body()
                println("NOTE REPO POST BODY: ${response.body()}")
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
            println("NOTE REPO POST ERROR ${e.message} ${e.stackTrace}")
            mapNetworkException(e)
        }
    }

    private fun extractErrorCode(body: String): String? {
        // Tymczasowo nie parsujemy treści błędu.
        // Dodamy obsługę kontraktu błędów w osobnym kroku.
        return null
    }
}
