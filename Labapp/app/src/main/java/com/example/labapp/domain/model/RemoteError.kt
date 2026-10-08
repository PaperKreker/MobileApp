package com.example.labapp.domain.model

enum class RemoteError {
    INVALID_CREDENTIALS,
    USER_ALREADY_EXISTS,
    WEAK_PASSWORD,
    EMAIL_CONFIRMATION_REQUIRED,
    NETWORK,
    UNKNOWN
}
