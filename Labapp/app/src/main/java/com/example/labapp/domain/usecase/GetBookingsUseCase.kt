package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.BookingRepository

class GetBookingsUseCase(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke() = bookingRepository.getBookings()
}
