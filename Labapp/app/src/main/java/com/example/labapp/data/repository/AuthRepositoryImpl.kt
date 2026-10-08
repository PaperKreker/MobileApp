package com.example.labapp.data.repository

import com.example.labapp.data.source.AuthRemoteDataSource
import com.example.labapp.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource
) : AuthRepository {

    override suspend fun signIn(email: String, password: String) = remoteDataSource.signIn(email, password)

    override suspend fun signUp(email: String, password: String): String = remoteDataSource.signUp(email, password)

    override suspend fun isSignedIn(): Boolean = remoteDataSource.isSignedIn()
}
