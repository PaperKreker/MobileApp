package com.example.labapp.domain.model

enum class ValidationError {
    REQUIRED,
    EMAIL_EMPTY,
    EMAIL_INVALID,
    PASSWORD_EMPTY,
    PASSWORD_TOO_SHORT,
    PASSWORDS_NOT_MATCH,
    TERMS_NOT_ACCEPTED,
    UNDERAGE,
    DATE_IN_FUTURE,
    LICENSE_NUMBER_INVALID,
    PHOTO_REQUIRED
}
