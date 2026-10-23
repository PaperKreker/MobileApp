package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.FavoritesRepository

class IsFavoriteUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    suspend operator fun invoke(carId: Long) = favoritesRepository.isFavorite(carId)
}
