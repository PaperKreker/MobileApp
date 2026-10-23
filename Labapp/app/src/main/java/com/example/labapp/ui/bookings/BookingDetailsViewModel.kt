package com.example.labapp.ui.bookings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.Repositories
import com.example.labapp.domain.model.Booking
import com.example.labapp.domain.usecase.CancelBookingUseCase
import com.example.labapp.domain.usecase.GetBookingUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class BookingDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val getBooking: GetBookingUseCase,
    private val cancelBooking: CancelBookingUseCase
) : ViewModel() {

    private val bookingId: Long = savedStateHandle[BookingDetailsFragment.ARG_BOOKING_ID] ?: 0L

    private val _booking = MutableStateFlow<Booking?>(null)
    val booking: StateFlow<Booking?> = _booking.asStateFlow()

    private val _cancelled = Channel<Unit>(Channel.CONFLATED)
    val cancelled: Flow<Unit> = _cancelled.receiveAsFlow()

    init {
        viewModelScope.launch {
            _booking.value = getBooking(bookingId)
        }
    }

    fun onCancelClick() {
        viewModelScope.launch {
            cancelBooking(bookingId)
            _cancelled.send(Unit)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val context = checkNotNull(this[APPLICATION_KEY])
                val bookings = Repositories.bookings(context)
                BookingDetailsViewModel(
                    createSavedStateHandle(),
                    GetBookingUseCase(bookings),
                    CancelBookingUseCase(bookings)
                )
            }
        }
    }
}
