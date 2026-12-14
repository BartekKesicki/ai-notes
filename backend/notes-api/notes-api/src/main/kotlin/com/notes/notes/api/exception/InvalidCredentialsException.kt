package com.notes.notes.api.exception

import com.notes.notes.api.dto.response.error.ErrorCode

class InvalidCredentialsException : BaseApplicationException(
    errorCode = ErrorCode.INVALID_CREDENTIALS,
    message = "Invalid email or password"
)