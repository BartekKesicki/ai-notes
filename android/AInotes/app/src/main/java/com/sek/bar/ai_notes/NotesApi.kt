package com.sek.bar.ai_notes

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface NotesApi {

    @GET("notes")
    suspend fun getNotes(): Response<GetAllNotesResponse>

    @POST("notes")
    suspend fun createNote(
        @Body request: CreateNoteRequest
    ): Response<CreateNoteResponse>
}