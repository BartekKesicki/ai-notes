package com.sek.bar.ai_notes

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.sek.bar.ai_notes.data.remote.api.NotesApi

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:9090/"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val notesApi: NotesApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
            .create(NotesApi::class.java)
    }
}
