package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.AuthRepository
import com.example.labapp.domain.repository.UserRepository

class UpdateAvatarUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(uri: String) {
        val user = authRepository.currentUser() ?: return
        userRepository.updateAvatar(user.id, uri)
    }
}
