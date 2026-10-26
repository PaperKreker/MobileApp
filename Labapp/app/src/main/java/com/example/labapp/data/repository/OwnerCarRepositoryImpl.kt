package com.example.labapp.data.repository

import com.example.labapp.data.model.NewCarDto
import com.example.labapp.data.source.OwnerCarRemoteDataSource
import com.example.labapp.domain.model.NewCar
import com.example.labapp.domain.repository.OwnerCarRepository

class OwnerCarRepositoryImpl(
    private val remoteDataSource: OwnerCarRemoteDataSource
) : OwnerCarRepository {

    override suspend fun addCar(ownerId: String, car: NewCar) {
        val folder = "$ownerId/${System.currentTimeMillis()}"
        val photoUrls = car.photoUris.mapIndexed { index, uri ->
            remoteDataSource.uploadPhoto("$folder/photo_$index.jpg", uri)
        }

        remoteDataSource.insertCar(
            NewCarDto(
                ownerId = ownerId,
                brand = car.brand,
                model = car.model,
                pricePerDay = car.pricePerDay,
                transmission = car.transmission,
                fuel = car.fuel,
                address = car.address,
                description = car.description,
                year = car.year,
                mileage = car.mileage,
                imageUrl = photoUrls.first(),
                photoUrls = photoUrls
            )
        )
    }
}
