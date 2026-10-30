package com.notes.notes.api.exception

import com.notes.notes.api.dto.response.error.ErrorCode

open class BaseApplicationException(
    val errorCode: ErrorCode,
    override val message: String
): RuntimeException(message) {

}