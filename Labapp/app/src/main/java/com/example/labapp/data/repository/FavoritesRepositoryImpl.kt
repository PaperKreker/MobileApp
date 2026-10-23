package com.example.labapp.data.repository

import com.example.labapp.data.local.FavoriteCarEntity
import com.example.labapp.data.local.FavoriteDao
import com.example.labapp.domain.model.Car
import com.example.labapp.domain.repository.FavoritesRepository

class FavoritesRepositoryImpl(
    private val favoriteDao: FavoriteDao
) : FavoritesRepository {

    override suspend fun getFavorites(): List<Car> = favoriteDao.getAll().map { it.toCar() }

    override suspend fun isFavorite(carId: Long): Boolean = favoriteDao.isFavorite(carId)

    override suspend fun add(car: Car) = favoriteDao.insert(car.toEntity())

    override suspend fun remove(carId: Long) = favoriteDao.delete(carId)

    private fun FavoriteCarEntity.toCar() = Car(
        id = carId,
        brand = brand,
        model = model,
        pricePerDay = pricePerDay,
        transmission = transmission,
        fuel = fuel,
        imageUrl = imageUrl,
        address = address,
        description = description
    )

    private fun Car.toEntity() = FavoriteCarEntity(
        carId = id,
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
