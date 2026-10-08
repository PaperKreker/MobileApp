package com.example.labapp.domain.usecase

import com.example.labapp.domain.model.SignUpData
import com.example.labapp.domain.model.User
import com.example.labapp.domain.repository.AuthRepository
import com.example.labapp.domain.repository.UserRepository

class RegisterUserUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(data: SignUpData) {
        val userId = authRepository.signUp(data.email.trim(), data.password)
        userRepository.saveUser(
            userId,
            User(
                email = data.email.trim(),
                lastName = data.lastName.trim(),
                firstName = data.firstName.trim(),
                middleName = data.middleName.trim(),
                birthDate = checkNotNull(data.birthDate),
                gender = checkNotNull(data.gender),
                avatarUri = data.avatarUri,
                licenseNumber = data.licenseNumber,
                licenseIssueDate = checkNotNull(data.licenseIssueDate),
                licensePhotoUri = checkNotNull(data.licensePhotoUri),
                passportPhotoUri = checkNotNull(data.passportPhotoUri)
            )
        )
    }
}
