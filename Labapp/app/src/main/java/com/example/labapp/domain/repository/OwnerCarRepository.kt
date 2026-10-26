package com.example.labapp.domain.repository

import com.example.labapp.domain.model.NewCar

interface OwnerCarRepository {
    suspend fun addCar(ownerId: String, car: NewCar)
}
