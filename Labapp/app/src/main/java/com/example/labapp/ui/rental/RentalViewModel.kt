package com.example.labapp.ui.rental

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.Repositories
import com.example.labapp.domain.model.BookingCost
import com.example.labapp.domain.model.Car
import com.example.labapp.domain.model.RemoteException
import com.example.labapp.domain.usecase.CreateBookingUseCase
import com.example.labapp.domain.usecase.GetCarUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface RentalUiState {
    data object Loading : RentalUiState
    data object Error : RentalUiState
    data class Content(
        val car: Car,
        val startDate: LocalDate,
        val endDate: LocalDate,
        val cost: BookingCost
    ) : RentalUiState
}

class RentalViewModel(
    savedStateHandle: SavedStateHandle,
    private val getCar: GetCarUseCase,
    private val createBooking: CreateBookingUseCase
) : ViewModel() {

    private val carId: Long = savedStateHandle[RentalFragment.ARG_CAR_ID] ?: 0L

    private val _state = MutableStateFlow<RentalUiState>(RentalUiState.Loading)
    val state: StateFlow<RentalUiState> = _state.asStateFlow()

    private val _bookingCreated = Channel<Unit>(Channel.CONFLATED)
    val bookingCreated: Flow<Unit> = _bookingCreated.receiveAsFlow()

    private val _bookingError = Channel<Unit>(Channel.CONFLATED)
    val bookingError: Flow<Unit> = _bookingError.receiveAsFlow()

    init {
        viewModelScope.launch {
            _state.value = try {
                val car = getCar(carId)
                val startDate = LocalDate.now().plusDays(1)
                val endDate = startDate.plusDays(DEFAULT_DAYS)
                RentalUiState.Content(car, startDate, endDate, BookingCost.calculate(car.pricePerDay, startDate, endDate))
            } catch (e: RemoteException) {
                RentalUiState.Error
            }
        }
    }

    fun onDatesSelected(startDate: LocalDate, endDate: LocalDate) {
        val content = _state.value as? RentalUiState.Content ?: return
        _state.value = content.copy(
            startDate = startDate,
            endDate = endDate,
            cost = BookingCost.calculate(content.car.pricePerDay, startDate, endDate)
        )
    }

    fun onContinueClick() {
        val content = _state.value as? RentalUiState.Content ?: return
        viewModelScope.launch {
            try {
                createBooking(content.car, content.startDate, content.endDate)
                _bookingCreated.send(Unit)
            } catch (e: Exception) {
                _bookingError.send(Unit)
            }
        }
    }

    companion object {
        private const val DEFAULT_DAYS = 3L

        val Factory = viewModelFactory {
            initializer {
                val context = checkNotNull(this[APPLICATION_KEY])
                RentalViewModel(
                    createSavedStateHandle(),
                    GetCarUseCase(Repositories.cars()),
                    CreateBookingUseCase(
                        Repositories.bookings(context),
                        Repositories.auth(),
                        Repositories.user(context)
                    )
                )
            }
        }
    }
}
