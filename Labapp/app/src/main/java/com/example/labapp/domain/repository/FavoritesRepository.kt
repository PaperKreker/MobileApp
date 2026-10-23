package com.example.labapp.domain.repository

import com.example.labapp.domain.model.Car

interface FavoritesRepository {
    suspend fun getFavorites(): List<Car>
    suspend fun isFavorite(carId: Long): Boolean
    suspend fun add(car: Car)
    suspend fun remove(carId: Long)
}
