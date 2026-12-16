package com.notes.notes.api.service

import com.notes.notes.api.dto.request.LoginRequest
import com.notes.notes.api.dto.request.RegisterRequest
import com.notes.notes.api.dto.response.LoginResponse
import com.notes.notes.api.dto.response.RegisterResponse
import com.notes.notes.api.entity.User
import com.notes.notes.api.exception.EmailAlreadyExistsException
import com.notes.notes.api.exception.InvalidCredentialsException
import com.notes.notes.api.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthServiceImpl(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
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

    override fun login(request: LoginRequest): LoginResponse {
        val user = userRepository.findByEmail(request.email)
            ?: throw InvalidCredentialsException()

        val isPasswordValid = passwordEncoder.matches(
            request.password,
            user.passwordHash
        )

        if (!isPasswordValid) {
            throw InvalidCredentialsException()
        }

        val userId = checkNotNull(user.id) {
            "User ID is missing"
        }

        val accessToken = jwtService.generateAccessToken(userId)

        return LoginResponse(
            id = userId,
            email = user.email,
            accessToken = accessToken
        )
    }
}