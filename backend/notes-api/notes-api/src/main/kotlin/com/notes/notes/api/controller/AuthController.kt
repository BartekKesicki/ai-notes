package com.notes.notes.api.controller

import com.notes.notes.api.dto.request.LoginRequest
import com.notes.notes.api.dto.request.RegisterRequest
import com.notes.notes.api.dto.response.LoginResponse
import com.notes.notes.api.dto.response.RegisterResponse
import com.notes.notes.api.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/api/auth/register")
    fun register(
        @Valid @RequestBody request: RegisterRequest
    ): ResponseEntity<RegisterResponse> {

        val response = authService.register(request)

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response)
    }

    @PostMapping("/api/auth/login")
    fun login(
        @Valid @RequestBody request: LoginRequest
    ): ResponseEntity<LoginResponse> {
        val response = authService.login(request)

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(response)
    }

}