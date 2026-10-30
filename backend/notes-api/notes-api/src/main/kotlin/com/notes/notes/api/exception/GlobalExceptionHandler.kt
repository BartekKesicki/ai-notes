package com.notes.notes.api.exception

import com.notes.notes.api.dto.response.error.ErrorCode
import com.notes.notes.api.dto.response.error.ErrorDetailRow
import com.notes.notes.api.dto.response.error.ErrorMessage
import com.notes.notes.api.dto.response.error.ErrorResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(NoteNotFoundException::class)
    fun handleNoteNotFound(
        exception: NoteNotFoundException
    ): ResponseEntity<ErrorResponse> {

        logger.info(
            "Note with id {} not found",
            exception.noteId
        )
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(
                ErrorResponse(
                    code = ErrorCode.NOTE_NOT_FOUND.code,
                    message = ErrorMessage.NOTE_NOT_FOUND
                )
            )
    }

    @ExceptionHandler(BaseApplicationException::class)
    fun handleApplicationException(
        exception: BaseApplicationException
    ): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(exception.errorCode.httpStatus)
            .body(ErrorResponse(
                code = exception.errorCode.code,
                message = exception.message)
            )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleHttpMessageNotReadableException(
        exception: HttpMessageNotReadableException
    ): ResponseEntity<ErrorResponse> {

        return ResponseEntity
            .status(ErrorCode.INVALID_REQUEST.httpStatus)
            .body(ErrorResponse(
                code = ErrorCode.INVALID_REQUEST.code,
                message = "Invalid request"
            ))
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(
        exception: MethodArgumentNotValidException
    ): ResponseEntity<ErrorResponse> {


        val details = exception.bindingResult.fieldErrors
            .map {
                ErrorDetailRow(
                    field = it.field,
                    message = it.defaultMessage ?: ErrorMessage.INVALID_VALUE,
                )
            }

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(
                ErrorResponse(
                    code = ErrorCode.VALIDATION_ERROR.code,
                    message = ErrorMessage.VALIDATION_FAILED,
                    details = details
                )
            )
    }
}