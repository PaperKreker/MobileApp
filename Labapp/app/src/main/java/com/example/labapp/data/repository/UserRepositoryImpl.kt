package com.example.labapp.data.repository

import com.example.labapp.data.model.ProfileDto
import com.example.labapp.data.source.DocumentsRemoteDataSource
import com.example.labapp.data.source.ProfileRemoteDataSource
import com.example.labapp.domain.model.User
import com.example.labapp.domain.repository.UserRepository

class UserRepositoryImpl(
    private val profileDataSource: ProfileRemoteDataSource,
    private val documentsDataSource: DocumentsRemoteDataSource
) : UserRepository {

    override suspend fun saveUser(userId: String, user: User) {
        val avatarPath = user.avatarUri?.let { documentsDataSource.uploadPhoto(userId, AVATAR, it) }
        val licensePhotoPath = documentsDataSource.uploadPhoto(userId, LICENSE, user.licensePhotoUri)
        val passportPhotoPath = documentsDataSource.uploadPhoto(userId, PASSPORT, user.passportPhotoUri)

        profileDataSource.insertProfile(
            ProfileDto(
                id = userId,
                email = user.email,
                lastName = user.lastName,
                firstName = user.firstName,
                middleName = user.middleName.ifBlank { null },
                birthDate = user.birthDate.toString(),
                gender = user.gender.name,
                licenseNumber = user.licenseNumber,
                licenseIssueDate = user.licenseIssueDate.toString(),
                avatarPath = avatarPath,
                licensePhotoPath = licensePhotoPath,
                passportPhotoPath = passportPhotoPath
            )
        )
    }

    private companion object {
        const val AVATAR = "avatar"
        const val LICENSE = "license"
        const val PASSPORT = "passport"
    }
}
