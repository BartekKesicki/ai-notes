package com.notes.notes.api.service

import com.notes.notes.api.dto.request.RegisterRequest
import com.notes.notes.api.dto.response.RegisterResponse
import com.notes.notes.api.entity.User
import com.notes.notes.api.exception.EmailAlreadyExistsException
import com.notes.notes.api.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthServiceImpl(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
): AuthService {

    override fun register(request: RegisterRequest): RegisterResponse {
        if (userRepository.existsByEmail(request.email)) {
            throw EmailAlreadyExistsException()
        }
        val passwordHash = requireNotNull(
            passwordEncoder.encode(request.password)
        ) {
            "Password encoding returned null"
        }

        val user = User(
            email = request.email,
            passwordHash = passwordHash
        )

        val savedUser = userRepository.save(user)

        val savedUserId = requireNotNull(savedUser.id) {
            "User ID was not generated after saving"
        }

        return RegisterResponse(
            id = savedUserId,
            email = savedUser.email
        )
    }
}