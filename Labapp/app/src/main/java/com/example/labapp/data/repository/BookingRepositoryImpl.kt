package com.example.labapp.data.repository

import com.example.labapp.data.local.BookingDao
import com.example.labapp.data.local.BookingEntity
import com.example.labapp.domain.model.Booking
import com.example.labapp.domain.model.Car
import com.example.labapp.domain.repository.BookingRepository
import java.time.LocalDate

class BookingRepositoryImpl(
    private val bookingDao: BookingDao
) : BookingRepository {

    override suspend fun getBookings(): List<Booking> = bookingDao.getAll().map { it.toBooking() }

    override suspend fun getBooking(id: Long): Booking? = bookingDao.getById(id)?.toBooking()

    override suspend fun create(booking: Booking) = bookingDao.insert(booking.toEntity())

    override suspend fun cancel(id: Long) = bookingDao.delete(id)

    private fun BookingEntity.toBooking() = Booking(
        id = id,
        number = number,
        car = Car(
            id = carId,
            brand = brand,
            model = model,
            pricePerDay = pricePerDay,
            transmission = "",
            fuel = "",
            imageUrl = imageUrl,
            address = address,
            description = ""
        ),
        startDate = LocalDate.ofEpochDay(startDate),
        endDate = LocalDate.ofEpochDay(endDate),
        driverName = driverName,
        licenseNumber = licenseNumber
    )

    private fun Booking.toEntity() = BookingEntity(
        number = number,
        carId = car.id,
        brand = car.brand,
        model = car.model,
        pricePerDay = car.pricePerDay,
        imageUrl = car.imageUrl,
        address = car.address,
        startDate = startDate.toEpochDay(),
        endDate = endDate.toEpochDay(),
        driverName = driverName,
        licenseNumber = licenseNumber
    )
}
