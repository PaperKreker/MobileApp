package com.example.labapp.domain.model

data class ProfileData(
    val fullName: String,
    val gender: Gender,
    val avatarPath: String?,
    val licenseNumber: String
)
