package com.example.labapp.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.Repositories
import com.example.labapp.domain.usecase.GetFavoritesUseCase
import com.example.labapp.ui.cars.CarsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val getFavorites: GetFavoritesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<CarsUiState>(CarsUiState.Loading)
    val state: StateFlow<CarsUiState> = _state.asStateFlow()

    fun loadFavorites() {
        viewModelScope.launch {
            _state.value = try {
                CarsUiState.Content(getFavorites())
            } catch (e: Exception) {
                CarsUiState.Error
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val context = checkNotNull(this[APPLICATION_KEY])
                FavoritesViewModel(GetFavoritesUseCase(Repositories.favorites(context)))
            }
        }
    }
}
