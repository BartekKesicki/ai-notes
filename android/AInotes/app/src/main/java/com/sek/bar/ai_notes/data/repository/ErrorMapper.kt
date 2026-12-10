package com.sek.bar.ai_notes.data.repository

import com.sek.bar.ai_notes.core.result.AppResult
import com.sek.bar.ai_notes.core.result.ErrorCategory
import com.sek.bar.ai_notes.core.result.ErrorCode
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.net.HttpURLConnection


fun mapHttpError(
    httpCode: Int,
    backendErrorCode: String?
): AppResult.Error = when(httpCode) {

        HttpURLConnection.HTTP_INTERNAL_ERROR -> AppResult.Error(
            errorCode = ErrorCode.INTERNAL_ERROR,
            errorCategory = ErrorCategory.SERVER
        )
        HttpURLConnection.HTTP_CONFLICT -> when (backendErrorCode) {
            "NOTE_VERSION_CONFLICT" -> AppResult.Error(
                errorCategory = ErrorCategory.CONFLICT,
                errorCode = ErrorCode.NOTE_VERSION_CONFLICT
            )

            else -> AppResult.Error(
                errorCategory = ErrorCategory.CONFLICT,
                errorCode = ErrorCode.UNKNOWN
            )
        }
        HttpURLConnection.HTTP_UNAUTHORIZED -> AppResult.Error(
            errorCode = ErrorCode.UNKNOWN,
            errorCategory = ErrorCategory.UNAUTHORIZED
        )
         HttpURLConnection.HTTP_BAD_REQUEST -> AppResult.Error(
            errorCode = ErrorCode.UNKNOWN,
            errorCategory = ErrorCategory.VALIDATION
         )
        else -> AppResult.Error(
            errorCode = ErrorCode.UNKNOWN,
            errorCategory = ErrorCategory.UNKNOWN
        )
    }


fun mapNetworkException(
    throwable: Throwable
): AppResult.Error = when (throwable) {
    is CancellationException -> throw throwable

    is IOException -> AppResult.Error(
        errorCategory = ErrorCategory.NETWORK,
        errorCode = ErrorCode.UNKNOWN
    )

    else -> AppResult.Error(
        errorCategory = ErrorCategory.UNKNOWN,
        errorCode = ErrorCode.UNKNOWN
    )
}