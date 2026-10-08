package com.example.labapp.domain.repository

import com.example.labapp.domain.model.User

interface UserRepository {
    suspend fun saveUser(userId: String, user: User)
}
