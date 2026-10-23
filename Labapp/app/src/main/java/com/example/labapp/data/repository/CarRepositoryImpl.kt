package com.example.labapp.data.repository

import com.example.labapp.data.model.CarDto
import com.example.labapp.data.source.CarRemoteDataSource
import com.example.labapp.domain.model.Car
import com.example.labapp.domain.repository.CarRepository

class CarRepositoryImpl(
    private val remoteDataSource: CarRemoteDataSource
) : CarRepository {

    override suspend fun getCars(): List<Car> = remoteDataSource.getCars().map { it.toCar() }

    override suspend fun getCar(id: Long): Car = remoteDataSource.getCar(id).toCar()

    override suspend fun searchCars(query: String): List<Car> = remoteDataSource.searchCars(query).map { it.toCar() }

    private fun CarDto.toCar() = Car(
        id = id,
        brand = brand,
        model = model,
        pricePerDay = pricePerDay,
        transmission = transmission,
        fuel = fuel,
        imageUrl = imageUrl,
        address = address,
        description = description
    )
}
