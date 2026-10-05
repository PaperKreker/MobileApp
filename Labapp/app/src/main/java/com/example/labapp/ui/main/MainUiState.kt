package com.example.labapp.ui.main

sealed interface MainUiState {
    data object Loading : MainUiState
    data object NoConnection : MainUiState
    data object Onboarding : MainUiState
    data object Main : MainUiState
}
