package com.example.labapp.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.Repositories
import com.example.labapp.domain.model.RemoteException
import com.example.labapp.domain.usecase.SearchCarsUseCase
import com.example.labapp.ui.cars.CarsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchResultsViewModel(
    savedStateHandle: SavedStateHandle,
    private val searchCars: SearchCarsUseCase
) : ViewModel() {

    private val query: String = savedStateHandle[SearchResultsFragment.ARG_QUERY] ?: ""

    private val _state = MutableStateFlow<CarsUiState>(CarsUiState.Loading)
    val state: StateFlow<CarsUiState> = _state.asStateFlow()

    init {
        search()
    }

    fun search() {
        _state.value = CarsUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                CarsUiState.Content(searchCars(query))
            } catch (e: RemoteException) {
                CarsUiState.Error
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                SearchResultsViewModel(createSavedStateHandle(), SearchCarsUseCase(Repositories.cars()))
            }
        }
    }
}
