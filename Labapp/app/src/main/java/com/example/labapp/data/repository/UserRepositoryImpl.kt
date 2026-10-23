package com.example.labapp.data.repository

import com.example.labapp.data.model.ProfileDto
import com.example.labapp.data.source.DocumentsRemoteDataSource
import com.example.labapp.data.source.ProfileRemoteDataSource
import com.example.labapp.domain.model.Gender
import com.example.labapp.domain.model.ProfileData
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

    override suspend fun getProfileData(userId: String): ProfileData? {
        val profile = profileDataSource.getProfile(userId) ?: return null
        return ProfileData(
            fullName = "${profile.firstName} ${profile.lastName}",
            gender = Gender.valueOf(profile.gender),
            avatarPath = profile.avatarPath,
            licenseNumber = profile.licenseNumber
        )
    }

    override suspend fun getAvatar(path: String): ByteArray = documentsDataSource.downloadPhoto(path)

    override suspend fun updateAvatar(userId: String, uri: String) {
        val path = documentsDataSource.uploadPhoto(userId, AVATAR, uri)
        profileDataSource.updateAvatarPath(userId, path)
    }

    private companion object {
        const val AVATAR = "avatar"
        const val LICENSE = "license"
        const val PASSPORT = "passport"
    }
}
