package com.sek.bar.ai_notes

import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException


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
        else -> AppResult.Error(
            errorCode = ErrorCode.UNKNOWN,
            errorCategory = ErrorCategory.UNKNOWN
        )
    }


fun mapNetworkException(
    throwable: Throwable
): AppResult.Error =
    when (throwable) {
        is SocketTimeoutException -> AppResult.Error(
            errorCategory = ErrorCategory.NETWORK,
            errorCode = ErrorCode.UNKNOWN
        )

        is IOException -> AppResult.Error(
            errorCategory = ErrorCategory.NETWORK,
            errorCode = ErrorCode.UNKNOWN
        )

        is CancellationException -> throw throwable

        else -> AppResult.Error(
            errorCategory = ErrorCategory.UNKNOWN,
            errorCode = ErrorCode.UNKNOWN
        )
    }