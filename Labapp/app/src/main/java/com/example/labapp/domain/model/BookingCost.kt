package com.example.labapp.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class BookingCost(
    val days: Int,
    val rentTotal: Int,
    val insuranceTotal: Int,
    val total: Int,
    val deposit: Int
) {
    companion object {
        const val INSURANCE_PER_DAY = 300
        const val DEPOSIT = 15000

        fun calculate(pricePerDay: Int, startDate: LocalDate, endDate: LocalDate): BookingCost {
            val days = ChronoUnit.DAYS.between(startDate, endDate).toInt().coerceAtLeast(1)
            val rentTotal = pricePerDay * days
            val insuranceTotal = INSURANCE_PER_DAY * days
            return BookingCost(
                days = days,
                rentTotal = rentTotal,
                insuranceTotal = insuranceTotal,
                total = rentTotal + insuranceTotal,
                deposit = DEPOSIT
            )
        }
    }
}
