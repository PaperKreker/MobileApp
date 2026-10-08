package com.example.labapp.domain.usecase

import com.example.labapp.domain.model.SignInData
import com.example.labapp.domain.repository.AuthRepository

class SignInUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(data: SignInData) = authRepository.signIn(data.email.trim(), data.password)
}
