package com.notes.notes.api.ai

class AiProviderException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)