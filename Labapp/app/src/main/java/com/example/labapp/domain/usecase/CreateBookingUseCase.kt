package com.example.labapp.domain.usecase

import com.example.labapp.domain.model.Booking
import com.example.labapp.domain.model.Car
import com.example.labapp.domain.repository.AuthRepository
import com.example.labapp.domain.repository.BookingRepository
import com.example.labapp.domain.repository.UserRepository
import java.time.LocalDate
import kotlin.random.Random

class CreateBookingUseCase(
    private val bookingRepository: BookingRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(car: Car, startDate: LocalDate, endDate: LocalDate) {
        val user = authRepository.currentUser()
        val profile = user?.let { userRepository.getProfileData(it.id) }

        bookingRepository.create(
            Booking(
                number = Random.nextInt(100000, 1000000).toString(),
                car = car,
                startDate = startDate,
                endDate = endDate,
                driverName = profile?.fullName ?: user?.name.orEmpty(),
                licenseNumber = profile?.licenseNumber.orEmpty()
            )
        )
    }
}
