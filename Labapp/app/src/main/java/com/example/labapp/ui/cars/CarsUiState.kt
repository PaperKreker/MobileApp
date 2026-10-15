package com.example.labapp.ui.cars

import com.example.labapp.domain.model.Car

sealed interface CarsUiState {
    data object Loading : CarsUiState
    data object Error : CarsUiState
    data class Content(val cars: List<Car>) : CarsUiState
}
