package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.CarRepository

class SearchCarsUseCase(
    private val carRepository: CarRepository
) {
    suspend operator fun invoke(query: String) = carRepository.searchCars(query.trim())
}
