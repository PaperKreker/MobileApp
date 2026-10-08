package com.example.labapp.ui.main

import com.example.labapp.domain.model.SignUpStep

sealed interface MainUiState {
    data object Loading : MainUiState
    data object NoConnection : MainUiState
    data object Onboarding : MainUiState
    data object Auth : MainUiState
    data object SignIn : MainUiState
    data class SignUp(val step: SignUpStep) : MainUiState
    data object Congratulations : MainUiState
    data object Main : MainUiState
}
