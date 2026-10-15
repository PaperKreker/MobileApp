package com.example.labapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.Repositories
import com.example.labapp.domain.model.RemoteError
import com.example.labapp.domain.model.RemoteException
import com.example.labapp.domain.model.UserProfile
import com.example.labapp.domain.usecase.GetUserProfileUseCase
import com.example.labapp.domain.usecase.SignOutUseCase
import com.example.labapp.domain.usecase.UpdateAvatarUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val getUserProfile: GetUserProfileUseCase,
    private val updateAvatar: UpdateAvatarUseCase,
    private val signOut: SignOutUseCase
) : ViewModel() {

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _errors = Channel<RemoteError>(Channel.BUFFERED)
    val errors: Flow<RemoteError> = _errors.receiveAsFlow()

    private val _signedOut = Channel<Unit>(Channel.CONFLATED)
    val signedOut: Flow<Unit> = _signedOut.receiveAsFlow()

    init {
        loadProfile()
    }

    fun onAvatarPicked(uri: String) {
        viewModelScope.launch {
            try {
                updateAvatar(uri)
                _profile.value = getUserProfile()
            } catch (e: RemoteException) {
                _errors.send(e.error)
            }
        }
    }

    fun onSignOutClick() {
        viewModelScope.launch {
            try {
                signOut()
                _signedOut.send(Unit)
            } catch (e: RemoteException) {
                _errors.send(e.error)
            }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            try {
                _profile.value = getUserProfile()
            } catch (e: RemoteException) {
                _errors.send(e.error)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val context = checkNotNull(this[APPLICATION_KEY])
                val authRepository = Repositories.auth()
                val userRepository = Repositories.user(context)
                ProfileViewModel(
                    GetUserProfileUseCase(authRepository, userRepository),
                    UpdateAvatarUseCase(authRepository, userRepository),
                    SignOutUseCase(authRepository)
                )
            }
        }
    }
}
