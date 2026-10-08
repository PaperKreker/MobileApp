package com.example.labapp.domain.usecase

import com.example.labapp.domain.model.SignInData
import com.example.labapp.domain.model.SignInField
import com.example.labapp.domain.model.ValidationError

class ValidateSignInUseCase {

    operator fun invoke(data: SignInData): Map<SignInField, ValidationError> = errorsOf(
        SignInField.EMAIL to validateEmail(data.email),
        SignInField.PASSWORD to if (data.password.isEmpty()) ValidationError.PASSWORD_EMPTY else null
    )
}
