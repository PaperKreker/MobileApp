package com.example.labapp.domain.usecase

import com.example.labapp.domain.model.ValidationError
import java.time.LocalDate

private const val MIN_PASSWORD_LENGTH = 8
private const val MIN_AGE = 18L
private val LICENSE_NUMBER_REGEX = Regex("^\\d{10}$")
private val EMAIL_REGEX = Regex("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")

private val today: () -> LocalDate = LocalDate::now

internal fun validateEmail(email: String): ValidationError? = when {
    email.isBlank() -> ValidationError.EMAIL_EMPTY
    !EMAIL_REGEX.matches(email.trim()) -> ValidationError.EMAIL_INVALID
    else -> null
}

internal fun validatePassword(password: String): ValidationError? = when {
    password.isEmpty() -> ValidationError.PASSWORD_EMPTY
    password.length < MIN_PASSWORD_LENGTH -> ValidationError.PASSWORD_TOO_SHORT
    else -> null
}

internal fun validatePasswordsMatch(password: String, repeatPassword: String): ValidationError? =
    if (repeatPassword != password) ValidationError.PASSWORDS_NOT_MATCH else null

internal fun validateAge(birthDate: LocalDate?): ValidationError? = when {
    birthDate == null || birthDate.isAfter(today()) -> validatePastDate(birthDate)
    birthDate.plusYears(MIN_AGE).isAfter(today()) -> ValidationError.UNDERAGE
    else -> null
}

internal fun validateLicenseNumber(licenseNumber: String): ValidationError? = when {
    licenseNumber.isBlank() -> ValidationError.REQUIRED
    !LICENSE_NUMBER_REGEX.matches(licenseNumber) -> ValidationError.LICENSE_NUMBER_INVALID
    else -> null
}

internal fun validatePastDate(date: LocalDate?): ValidationError? = when {
    date == null -> ValidationError.REQUIRED
    date.isAfter(today()) -> ValidationError.DATE_IN_FUTURE
    else -> null
}

internal fun <F> errorsOf(vararg checks: Pair<F, ValidationError?>): Map<F, ValidationError> =
    checks.mapNotNull { (field, error) -> error?.let { field to it } }.toMap()
