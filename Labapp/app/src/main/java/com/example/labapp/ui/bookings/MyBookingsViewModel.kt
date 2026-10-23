package com.example.labapp.ui.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.Repositories
import com.example.labapp.domain.model.Booking
import com.example.labapp.domain.usecase.GetBookingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MyBookingsViewModel(
    private val getBookings: GetBookingsUseCase
) : ViewModel() {

    private val _bookings = MutableStateFlow<List<Booking>?>(null)
    val bookings: StateFlow<List<Booking>?> = _bookings.asStateFlow()

    fun loadBookings() {
        viewModelScope.launch {
            _bookings.value = getBookings()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val context = checkNotNull(this[APPLICATION_KEY])
                MyBookingsViewModel(GetBookingsUseCase(Repositories.bookings(context)))
            }
        }
    }
}
