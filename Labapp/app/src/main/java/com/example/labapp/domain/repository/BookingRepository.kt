package com.example.labapp.domain.repository

import com.example.labapp.domain.model.Booking

interface BookingRepository {
    suspend fun getBookings(): List<Booking>
    suspend fun getBooking(id: Long): Booking?
    suspend fun create(booking: Booking)
    suspend fun cancel(id: Long)
}
