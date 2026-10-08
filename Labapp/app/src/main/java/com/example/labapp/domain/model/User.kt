package com.example.labapp.domain.model

import java.time.LocalDate

data class User(
    val email: String,
    val lastName: String,
    val firstName: String,
    val middleName: String,
    val birthDate: LocalDate,
    val gender: Gender,
    val avatarUri: String?,
    val licenseNumber: String,
    val licenseIssueDate: LocalDate,
    val licensePhotoUri: String,
    val passportPhotoUri: String
)
