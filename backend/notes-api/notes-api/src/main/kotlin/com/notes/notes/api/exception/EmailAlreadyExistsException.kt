package com.notes.notes.api.exception

import com.notes.notes.api.dto.response.error.ErrorCode

class EmailAlreadyExistsException : BaseApplicationException(
    errorCode = ErrorCode.EMAIL_ALREADY_EXISTS,
    message = "Email already exists"
)