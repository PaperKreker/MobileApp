package com.example.labapp.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.Repositories
import com.example.labapp.domain.model.RemoteException
import com.example.labapp.domain.usecase.GetCarsUseCase
import com.example.labapp.ui.cars.CarsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val getCars: GetCarsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<CarsUiState>(CarsUiState.Loading)
    val state: StateFlow<CarsUiState> = _state.asStateFlow()

    init {
        loadCars()
    }

    fun loadCars() {
        _state.value = CarsUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                CarsUiState.Content(getCars())
            } catch (e: RemoteException) {
                CarsUiState.Error
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { CatalogViewModel(GetCarsUseCase(Repositories.cars())) }
        }
    }
}
