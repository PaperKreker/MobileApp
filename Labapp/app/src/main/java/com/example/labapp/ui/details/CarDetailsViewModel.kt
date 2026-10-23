package com.example.labapp.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.Repositories
import com.example.labapp.domain.model.Car
import com.example.labapp.domain.model.RemoteException
import com.example.labapp.domain.usecase.GetCarUseCase
import com.example.labapp.domain.usecase.IsFavoriteUseCase
import com.example.labapp.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface CarDetailsUiState {
    data object Loading : CarDetailsUiState
    data object Error : CarDetailsUiState
    data class Content(val car: Car, val isFavorite: Boolean) : CarDetailsUiState
}

class CarDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val getCar: GetCarUseCase,
    private val isFavorite: IsFavoriteUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val carId: Long = savedStateHandle[CarDetailsFragment.ARG_CAR_ID] ?: 0L

    private val _state = MutableStateFlow<CarDetailsUiState>(CarDetailsUiState.Loading)
    val state: StateFlow<CarDetailsUiState> = _state.asStateFlow()

    private val _favoriteError = Channel<Unit>(Channel.CONFLATED)
    val favoriteError: Flow<Unit> = _favoriteError.receiveAsFlow()

    init {
        viewModelScope.launch {
            _state.value = try {
                CarDetailsUiState.Content(getCar(carId), isFavorite(carId))
            } catch (e: RemoteException) {
                CarDetailsUiState.Error
            }
        }
    }

    fun onFavoriteClick() {
        val content = _state.value as? CarDetailsUiState.Content ?: return
        viewModelScope.launch {
            try {
                val nowFavorite = toggleFavorite(content.car)
                _state.value = content.copy(isFavorite = nowFavorite)
            } catch (e: Exception) {
                _favoriteError.send(Unit)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val context = checkNotNull(this[APPLICATION_KEY])
                val favorites = Repositories.favorites(context)
                CarDetailsViewModel(
                    createSavedStateHandle(),
                    GetCarUseCase(Repositories.cars()),
                    IsFavoriteUseCase(favorites),
                    ToggleFavoriteUseCase(favorites)
                )
            }
        }
    }
}
