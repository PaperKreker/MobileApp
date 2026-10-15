package com.example.labapp.domain.model

import java.time.LocalDate

data class AuthUser(
    val id: String,
    val email: String,
    val name: String?,
    val joinedAt: LocalDate?,
    val googleEmail: String?
)
