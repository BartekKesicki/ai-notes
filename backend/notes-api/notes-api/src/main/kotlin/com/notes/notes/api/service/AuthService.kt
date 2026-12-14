package com.notes.notes.api.service

import com.notes.notes.api.dto.request.LoginRequest
import com.notes.notes.api.dto.request.RegisterRequest
import com.notes.notes.api.dto.response.LoginResponse
import com.notes.notes.api.dto.response.RegisterResponse


interface AuthService {
    fun register(request: RegisterRequest): RegisterResponse
    fun login(request: LoginRequest): LoginResponse
}