package com.example.labapp.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.repository.NetworkRepositoryImpl
import com.example.labapp.data.repository.OnboardingRepositoryImpl
import com.example.labapp.data.source.OnboardingLocalDataSource
import com.example.labapp.data.source.NetworkStatusDataSource
import com.example.labapp.domain.usecase.CheckInternetConnectionUseCase
import com.example.labapp.domain.usecase.CompleteOnboardingUseCase
import com.example.labapp.domain.usecase.IsOnboardingCompletedUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MainViewModel(
    private val checkInternetConnection: CheckInternetConnectionUseCase,
    private val isOnboardingCompleted: IsOnboardingCompletedUseCase,
    private val completeOnboarding: CompleteOnboardingUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    var onboardingPage = 0
        private set

    init {
        load()
    }

    fun onRetryClick() {
        load()
    }

    fun onOnboardingPageSelected(position: Int) {
        onboardingPage = position
    }

    fun onOnboardingFinished() {
        completeOnboarding()
        _uiState.value = MainUiState.Main
    }

    private fun load() {
        _uiState.value = MainUiState.Loading
        viewModelScope.launch {
            delay(LOADING_DURATION_MS.milliseconds)
            _uiState.value = when {
                !checkInternetConnection() -> MainUiState.NoConnection
                isOnboardingCompleted() -> MainUiState.Main
                else -> MainUiState.Onboarding
            }
        }
    }

    companion object {
        private const val LOADING_DURATION_MS = 2000L

        val Factory = viewModelFactory {
            initializer {
                val context = checkNotNull(this[APPLICATION_KEY])
                val networkRepository = NetworkRepositoryImpl(NetworkStatusDataSource(context))
                val onboardingRepository = OnboardingRepositoryImpl(OnboardingLocalDataSource(context))
                MainViewModel(
                    CheckInternetConnectionUseCase(networkRepository),
                    IsOnboardingCompletedUseCase(onboardingRepository),
                    CompleteOnboardingUseCase(onboardingRepository)
                )
            }
        }
    }
}
