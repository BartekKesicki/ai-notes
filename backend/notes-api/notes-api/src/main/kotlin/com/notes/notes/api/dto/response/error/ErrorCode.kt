package com.notes.notes.api.dto.response.error

import org.springframework.http.HttpStatus

enum class ErrorCode(
    val code: String,
    val httpStatus: HttpStatus
) {
    NOTE_NOT_FOUND(code = "NOTE_NOT_FOUND", httpStatus = HttpStatus.NOT_FOUND),
    VALIDATION_ERROR(code = "VALIDATION_ERROR", httpStatus = HttpStatus.BAD_REQUEST),
    INTERNAL_SERVER_ERROR(code = "INTERNAL_SERVER_ERROR", httpStatus = HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_REQUEST(code = "INVALID_REQUEST", httpStatus = HttpStatus.BAD_REQUEST),
    EMAIL_ALREADY_EXISTS(code = "EMAIL_ALREADY_EXISTS", httpStatus = HttpStatus.CONFLICT),
    INVALID_CREDENTIALS(code = "INVALID_CREDENTIALS", httpStatus = HttpStatus.UNAUTHORIZED)
}