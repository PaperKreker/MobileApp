package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.AuthRepository

class SignInWithGoogleUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(idToken: String, rawNonce: String) = authRepository.signInWithGoogle(idToken, rawNonce)
}
