package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.CarRepository

class GetCarUseCase(
    private val carRepository: CarRepository
) {
    suspend operator fun invoke(id: Long) = carRepository.getCar(id)
}
