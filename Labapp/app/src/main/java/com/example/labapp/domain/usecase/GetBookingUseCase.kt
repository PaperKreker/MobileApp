package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.BookingRepository

class GetBookingUseCase(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(id: Long) = bookingRepository.getBooking(id)
}
