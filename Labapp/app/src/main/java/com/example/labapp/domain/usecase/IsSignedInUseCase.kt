package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.AuthRepository

class IsSignedInUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Boolean = authRepository.isSignedIn()
}
