package com.example.labapp.ui.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.labapp.data.Repositories
import com.example.labapp.domain.model.NewCar
import com.example.labapp.domain.usecase.AddOwnerCarUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class AddCarViewModel(
    private val addOwnerCar: AddOwnerCarUseCase
) : ViewModel() {

    var address = ""
    var year = ""
    var brand = ""
    var model = ""
    var transmission = ""
    var fuel = ""
    var mileage = ""
    var price = ""
    var description = ""

    private val _photos = MutableStateFlow<List<String>>(emptyList())
    val photos: StateFlow<List<String>> = _photos.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _carAdded = Channel<Unit>(Channel.CONFLATED)
    val carAdded: Flow<Unit> = _carAdded.receiveAsFlow()

    private val _sendError = Channel<Unit>(Channel.CONFLATED)
    val sendError: Flow<Unit> = _sendError.receiveAsFlow()

    fun start() {
        address = ""
        year = ""
        brand = ""
        model = ""
        transmission = ""
        fuel = ""
        mileage = ""
        price = ""
        description = ""
        _photos.value = emptyList()
    }

    fun isAddressFilled(): Boolean = address.isNotBlank()

    fun isInfoFilled(): Boolean =
        year.isNotBlank() && brand.isNotBlank() && model.isNotBlank() &&
            transmission.isNotBlank() && fuel.isNotBlank() && mileage.isNotBlank() &&
            price.isNotBlank() && description.isNotBlank()

    fun freePhotoSlots(): Int = MAX_PHOTOS - _photos.value.size

    fun addPhotos(uris: List<String>) {
        _photos.value = (_photos.value + uris).take(MAX_PHOTOS)
    }

    fun onSendClick() {
        if (_isSending.value) return

        val car = NewCar(
            address = address.trim(),
            year = year.toInt(),
            brand = brand.trim(),
            model = model.trim(),
            pricePerDay = price.toInt(),
            transmission = transmission,
            fuel = fuel,
            mileage = mileage.toInt(),
            description = description.trim(),
            photoUris = _photos.value
        )

        viewModelScope.launch {
            _isSending.value = true
            try {
                addOwnerCar(car)
                _carAdded.send(Unit)
            } catch (e: Exception) {
                _sendError.send(Unit)
            } finally {
                _isSending.value = false
            }
        }
    }

    companion object {
        const val MAX_PHOTOS = 5

        val Factory = viewModelFactory {
            initializer {
                val context = checkNotNull(this[APPLICATION_KEY])
                AddCarViewModel(AddOwnerCarUseCase(Repositories.auth(), Repositories.ownerCars(context)))
            }
        }
    }
}
