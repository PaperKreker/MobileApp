package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.CarRepository

class GetCarsUseCase(
    private val carRepository: CarRepository
) {
    suspend operator fun invoke() = carRepository.getCars()
}
