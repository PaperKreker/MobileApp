package com.example.labapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: String,
    val carId: Long,
    val brand: String,
    val model: String,
    val pricePerDay: Int,
    val imageUrl: String?,
    val address: String,
    val startDate: Long,
    val endDate: Long,
    val driverName: String,
    val licenseNumber: String
)
