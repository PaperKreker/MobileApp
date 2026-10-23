package com.example.labapp.domain.model

import java.time.LocalDate

data class Booking(
    val id: Long = 0,
    val number: String,
    val car: Car,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val driverName: String,
    val licenseNumber: String
) {
    val cost: BookingCost
        get() = BookingCost.calculate(car.pricePerDay, startDate, endDate)

    fun isActive(today: LocalDate = LocalDate.now()): Boolean = !endDate.isBefore(today)
}
