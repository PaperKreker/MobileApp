package com.example.labapp.domain.model

import java.time.LocalDate

data class SignUpData(
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val termsAccepted: Boolean = false,
    val lastName: String = "",
    val firstName: String = "",
    val middleName: String = "",
    val birthDate: LocalDate? = null,
    val gender: Gender? = null,
    val avatarUri: String? = null,
    val licenseNumber: String = "",
    val licenseIssueDate: LocalDate? = null,
    val licensePhotoUri: String? = null,
    val passportPhotoUri: String? = null
)
