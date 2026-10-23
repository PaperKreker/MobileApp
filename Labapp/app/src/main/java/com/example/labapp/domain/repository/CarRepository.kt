package com.example.labapp.domain.repository

import com.example.labapp.domain.model.Car

interface CarRepository {
    suspend fun getCars(): List<Car>
    suspend fun getCar(id: Long): Car
    suspend fun searchCars(query: String): List<Car>
}
