package com.example.labapp.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.repository.AuthRepositoryImpl
import com.example.labapp.data.repository.NetworkRepositoryImpl
import com.example.labapp.data.repository.OnboardingRepositoryImpl
import com.example.labapp.data.repository.UserRepositoryImpl
import com.example.labapp.data.source.AuthRemoteDataSource
import com.example.labapp.data.source.DocumentsRemoteDataSource
import com.example.labapp.data.source.NetworkStatusDataSource
import com.example.labapp.data.source.OnboardingLocalDataSource
import com.example.labapp.data.source.ProfileRemoteDataSource
import com.example.labapp.data.source.SupabaseClientProvider
import com.example.labapp.domain.model.RemoteError
import com.example.labapp.domain.model.RemoteException
import com.example.labapp.domain.model.SignInData
import com.example.labapp.domain.model.SignInField
import com.example.labapp.domain.model.SignUpData
import com.example.labapp.domain.model.SignUpField
import com.example.labapp.domain.model.SignUpStep
import com.example.labapp.domain.model.ValidationError
import com.example.labapp.domain.usecase.CheckInternetConnectionUseCase
import com.example.labapp.domain.usecase.CompleteOnboardingUseCase
import com.example.labapp.domain.usecase.IsOnboardingCompletedUseCase
import com.example.labapp.domain.usecase.IsSignedInUseCase
import com.example.labapp.domain.usecase.RegisterUserUseCase
import com.example.labapp.domain.usecase.SignInUseCase
import com.example.labapp.domain.usecase.SignInWithGoogleUseCase
import com.example.labapp.domain.usecase.ValidateSignInUseCase
import com.example.labapp.domain.usecase.ValidateSignUpUseCase
import com.example.labapp.ui.auth.GoogleSignInResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MainViewModel(
    private val checkInternetConnection: CheckInternetConnectionUseCase,
    private val isOnboardingCompleted: IsOnboardingCompletedUseCase,
    private val completeOnboarding: CompleteOnboardingUseCase,
    private val isSignedIn: IsSignedInUseCase,
    private val validateSignIn: ValidateSignInUseCase,
    private val signIn: SignInUseCase,
    private val signInWithGoogle: SignInWithGoogleUseCase,
    private val validateSignUp: ValidateSignUpUseCase,
    private val registerUser: RegisterUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _isRequestInProgress = MutableStateFlow(false)
    val isRequestInProgress: StateFlow<Boolean> = _isRequestInProgress.asStateFlow()

    private val _remoteErrors = Channel<RemoteError>(Channel.BUFFERED)
    val remoteErrors: Flow<RemoteError> = _remoteErrors.receiveAsFlow()

    private val _signInErrors = MutableStateFlow<Map<SignInField, ValidationError>>(emptyMap())
    val signInErrors: StateFlow<Map<SignInField, ValidationError>> = _signInErrors.asStateFlow()

    var signInData = SignInData()
        private set

    private val _signUpErrors = MutableStateFlow<Map<SignUpField, ValidationError>>(emptyMap())
    val signUpErrors: StateFlow<Map<SignUpField, ValidationError>> = _signUpErrors.asStateFlow()

    var signUpData = SignUpData()
        private set

    private var signUpOrigin: MainUiState = MainUiState.Auth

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
        _uiState.value = MainUiState.Auth
    }

    fun onAuthSignInClick() {
        _uiState.value = MainUiState.SignIn
    }

    fun onSignInDataChanged(field: SignInField, update: SignInData.() -> SignInData) {
        signInData = signInData.update()
        if (field in _signInErrors.value) {
            _signInErrors.value -= field
        }
    }

    fun onSignInClick() {
        val errors = validateSignIn(signInData)
        _signInErrors.value = errors
        if (errors.isNotEmpty()) return

        runRequest {
            signIn(signInData)
            signInData = SignInData()
            _uiState.value = MainUiState.Main
        }
    }

    fun onGoogleSignInResult(result: GoogleSignInResult) {
        when (result) {
            is GoogleSignInResult.Success -> runRequest {
                signInWithGoogle(result.idToken, result.rawNonce)
                signInData = SignInData()
                _uiState.value = MainUiState.Main
            }
            is GoogleSignInResult.Failure -> _remoteErrors.trySend(result.error)
            GoogleSignInResult.Cancelled -> Unit
        }
    }

    fun onRegisterClick() {
        signUpOrigin = _uiState.value
        signUpData = SignUpData()
        _signUpErrors.value = emptyMap()
        _uiState.value = MainUiState.SignUp(SignUpStep.ACCOUNT)
    }

    fun onSignUpDataChanged(field: SignUpField, update: SignUpData.() -> SignUpData) {
        signUpData = signUpData.update()
        if (field in _signUpErrors.value) {
            _signUpErrors.value -= field
        }
    }

    fun onSignUpNextClick() {
        val step = (_uiState.value as? MainUiState.SignUp)?.step ?: return
        val errors = validateSignUp(signUpData, step)
        _signUpErrors.value = errors
        if (errors.isNotEmpty()) return

        when (step) {
            SignUpStep.ACCOUNT -> _uiState.value = MainUiState.SignUp(SignUpStep.PERSONAL_DATA)
            SignUpStep.PERSONAL_DATA -> _uiState.value = MainUiState.SignUp(SignUpStep.DOCUMENTS)
            SignUpStep.DOCUMENTS -> runRequest {
                registerUser(signUpData)
                signUpData = SignUpData()
                _uiState.value = MainUiState.Congratulations
            }
        }
    }

    fun onBackClick(): Boolean {
        if (_isRequestInProgress.value) return true

        _uiState.value = when (val state = _uiState.value) {
            MainUiState.SignIn -> MainUiState.Auth
            is MainUiState.SignUp -> {
                _signUpErrors.value = emptyMap()
                when (state.step) {
                    SignUpStep.ACCOUNT -> signUpOrigin
                    SignUpStep.PERSONAL_DATA -> MainUiState.SignUp(SignUpStep.ACCOUNT)
                    SignUpStep.DOCUMENTS -> MainUiState.SignUp(SignUpStep.PERSONAL_DATA)
                }
            }
            else -> return false
        }
        return true
    }

    fun onCongratulationsNextClick() {
        _uiState.value = MainUiState.Main
    }

    private fun runRequest(request: suspend () -> Unit) {
        if (_isRequestInProgress.value) return

        viewModelScope.launch {
            _isRequestInProgress.value = true
            try {
                request()
            } catch (e: RemoteException) {
                _remoteErrors.send(e.error)
            } finally {
                _isRequestInProgress.value = false
            }
        }
    }

    private fun load() {
        _uiState.value = MainUiState.Loading
        viewModelScope.launch {
            delay(LOADING_DURATION_MS.milliseconds)
            _uiState.value = when {
                !checkInternetConnection() -> MainUiState.NoConnection
                isSignedIn() -> MainUiState.Main
                isOnboardingCompleted() -> MainUiState.Auth
                else -> MainUiState.Onboarding
            }
        }
    }

    companion object {
        private const val LOADING_DURATION_MS = 2000L

        val Factory = viewModelFactory {
            initializer {
                val context = checkNotNull(this[APPLICATION_KEY])
                val supabase = SupabaseClientProvider.client
                val networkRepository = NetworkRepositoryImpl(NetworkStatusDataSource(context))
                val onboardingRepository = OnboardingRepositoryImpl(OnboardingLocalDataSource(context))
                val authRepository = AuthRepositoryImpl(AuthRemoteDataSource(supabase))
                val userRepository = UserRepositoryImpl(
                    ProfileRemoteDataSource(supabase),
                    DocumentsRemoteDataSource(context, supabase)
                )
                MainViewModel(
                    CheckInternetConnectionUseCase(networkRepository),
                    IsOnboardingCompletedUseCase(onboardingRepository),
                    CompleteOnboardingUseCase(onboardingRepository),
                    IsSignedInUseCase(authRepository),
                    ValidateSignInUseCase(),
                    SignInUseCase(authRepository),
                    SignInWithGoogleUseCase(authRepository),
                    ValidateSignUpUseCase(),
                    RegisterUserUseCase(authRepository, userRepository)
                )
            }
        }
    }
}
