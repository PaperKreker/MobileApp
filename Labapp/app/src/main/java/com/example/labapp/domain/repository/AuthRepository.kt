package com.example.labapp.domain.repository

import com.example.labapp.domain.model.AuthUser

interface AuthRepository {
    suspend fun signIn(email: String, password: String)
    suspend fun signInWithGoogle(idToken: String, rawNonce: String)
    suspend fun signUp(email: String, password: String): String
    suspend fun isSignedIn(): Boolean
    fun currentUser(): AuthUser?
    suspend fun signOut()
}
