package com.example.labapp.domain.usecase

import com.example.labapp.domain.model.SignUpData
import com.example.labapp.domain.model.SignUpField
import com.example.labapp.domain.model.SignUpStep
import com.example.labapp.domain.model.ValidationError

class ValidateSignUpUseCase {

    operator fun invoke(data: SignUpData, step: SignUpStep): Map<SignUpField, ValidationError> =
        when (step) {
            SignUpStep.ACCOUNT -> validateAccount(data)
            SignUpStep.PERSONAL_DATA -> validatePersonalData(data)
            SignUpStep.DOCUMENTS -> validateDocuments(data)
        }

    private fun validateAccount(data: SignUpData) = errorsOf(
        SignUpField.EMAIL to validateEmail(data.email),
        SignUpField.PASSWORD to validatePassword(data.password),
        SignUpField.REPEAT_PASSWORD to validatePasswordsMatch(data.password, data.repeatPassword),
        SignUpField.TERMS to if (!data.termsAccepted) ValidationError.TERMS_NOT_ACCEPTED else null
    )

    private fun validatePersonalData(data: SignUpData) = errorsOf(
        SignUpField.LAST_NAME to if (data.lastName.isBlank()) ValidationError.REQUIRED else null,
        SignUpField.FIRST_NAME to if (data.firstName.isBlank()) ValidationError.REQUIRED else null,
        SignUpField.BIRTH_DATE to validateAge(data.birthDate),
        SignUpField.GENDER to if (data.gender == null) ValidationError.REQUIRED else null
    )

    private fun validateDocuments(data: SignUpData) = errorsOf(
        SignUpField.LICENSE_NUMBER to validateLicenseNumber(data.licenseNumber),
        SignUpField.LICENSE_ISSUE_DATE to validatePastDate(data.licenseIssueDate),
        SignUpField.LICENSE_PHOTO to if (data.licensePhotoUri == null) ValidationError.PHOTO_REQUIRED else null,
        SignUpField.PASSPORT_PHOTO to if (data.passportPhotoUri == null) ValidationError.PHOTO_REQUIRED else null
    )
}
