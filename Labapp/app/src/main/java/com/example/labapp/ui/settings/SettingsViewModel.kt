package com.example.labapp.ui.settings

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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val getUserProfile: GetUserProfileUseCase
) : ViewModel() {

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _errors = Channel<RemoteError>(Channel.BUFFERED)
    val errors: Flow<RemoteError> = _errors.receiveAsFlow()

    fun loadProfile() {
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
                SettingsViewModel(GetUserProfileUseCase(Repositories.auth(), Repositories.user(context)))
            }
        }
    }
}
