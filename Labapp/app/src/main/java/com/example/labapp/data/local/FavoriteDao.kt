package com.example.labapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites")
    suspend fun getAll(): List<FavoriteCarEntity>

    @Query("SELECT COUNT(*) > 0 FROM favorites WHERE carId = :carId")
    suspend fun isFavorite(carId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(car: FavoriteCarEntity)

    @Query("DELETE FROM favorites WHERE carId = :carId")
    suspend fun delete(carId: Long)
}
