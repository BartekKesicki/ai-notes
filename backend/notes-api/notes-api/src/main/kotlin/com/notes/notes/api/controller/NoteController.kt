package com.notes.notes.api.controller

import com.notes.notes.api.dto.request.CreateNoteRequest
import com.notes.notes.api.dto.response.CreateNoteResponse
import com.notes.notes.api.dto.response.GetAllNotesResponse
import com.notes.notes.api.dto.response.GetNoteResponse
import com.notes.notes.api.service.NoteService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
class NoteController(
    val noteService: NoteService
) {

    @PostMapping("/notes")
    fun save(@Valid @RequestBody request: CreateNoteRequest): ResponseEntity<CreateNoteResponse> {
        val response = noteService.save(request)
        return ResponseEntity
            .created(URI.create("/notes/${response.id}"))
            .body(response)
    }

    @GetMapping("/notes")
    fun getAll(): GetAllNotesResponse {
        return noteService.getAll()
    }

    @GetMapping("/notes/{id}")
    fun get(@PathVariable id: Long): GetNoteResponse {
        return noteService.findById(id = id)
    }

    @DeleteMapping("/notes/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        noteService.delete(id = id)
        return ResponseEntity.noContent().build()
    }
}