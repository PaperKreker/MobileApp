package com.example.labapp.domain.usecase

import com.example.labapp.domain.model.RemoteException
import com.example.labapp.domain.model.UserProfile
import com.example.labapp.domain.repository.AuthRepository
import com.example.labapp.domain.repository.UserRepository

class GetUserProfileUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): UserProfile? {
        val user = authRepository.currentUser() ?: return null
        val profileData = userRepository.getProfileData(user.id)

        val avatar = try {
            profileData?.avatarPath?.let { userRepository.getAvatar(it) }
        } catch (e: RemoteException) {
            null
        }

        return UserProfile(
            name = profileData?.fullName ?: user.name.orEmpty(),
            email = user.email,
            gender = profileData?.gender,
            joinedAt = user.joinedAt,
            googleEmail = user.googleEmail,
            avatar = avatar
        )
    }
}
