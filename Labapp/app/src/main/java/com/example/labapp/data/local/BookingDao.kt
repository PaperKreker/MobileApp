package com.example.labapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BookingDao {

    @Query("SELECT * FROM bookings ORDER BY startDate DESC")
    suspend fun getAll(): List<BookingEntity>

    @Query("SELECT * FROM bookings WHERE id = :id")
    suspend fun getById(id: Long): BookingEntity?

    @Insert
    suspend fun insert(booking: BookingEntity)

    @Query("DELETE FROM bookings WHERE id = :id")
    suspend fun delete(id: Long)
}
