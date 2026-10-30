package com.sek.bar.ai_notes

sealed class AppResult<out T> {
    data class Success<T>(val result: T): AppResult<T>()
    data class Error(val errorCategory: ErrorCategory,
                     val errorCode: ErrorCode
    ): AppResult<Nothing>()
}