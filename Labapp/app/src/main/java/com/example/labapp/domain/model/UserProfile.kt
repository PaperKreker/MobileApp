package com.example.labapp.domain.model

import java.time.LocalDate

class UserProfile(
    val name: String,
    val email: String,
    val gender: Gender?,
    val joinedAt: LocalDate?,
    val googleEmail: String?,
    val avatar: ByteArray?
)
