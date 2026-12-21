package com.notes.notes.api.exception

import com.notes.notes.api.ai.AiProviderException
import com.notes.notes.api.dto.response.error.ErrorCode
import com.notes.notes.api.dto.response.error.ErrorMessage
import com.notes.notes.api.dto.response.error.ErrorResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
open class UnexpectedExceptionHandler(
) {

    private val logger = LoggerFactory.getLogger(UnexpectedExceptionHandler::class.java)

    @ExceptionHandler(Exception::class)
    fun handleUnexpectedException(
        exception: Exception
    ): ResponseEntity<ErrorResponse> {

        logger.error(ErrorMessage.UNEXPECTED_ERROR, exception)

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse(
                code = ErrorCode.INTERNAL_SERVER_ERROR.code,
                message = ErrorMessage.INTERNAL_SERVER_ERROR
            ))
    }

    @ExceptionHandler(AiProviderException::class)
    fun handleAiProviderException(
        exception: AiProviderException
    ): ResponseEntity<ErrorResponse> {

        logger.error("AI provider error", exception)

        return ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(
                ErrorResponse(
                    code = ErrorCode.INTERNAL_SERVER_ERROR.code,
                    message = "AI service is temporarily unavailable"
                )
            )
    }
}