package com.example.labapp.domain.repository

import com.example.labapp.domain.model.ProfileData
import com.example.labapp.domain.model.User

interface UserRepository {
    suspend fun saveUser(userId: String, user: User)
    suspend fun getProfileData(userId: String): ProfileData?
    suspend fun getAvatar(path: String): ByteArray
    suspend fun updateAvatar(userId: String, uri: String)
}
