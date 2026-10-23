package com.example.labapp.domain.usecase

import com.example.labapp.domain.model.Car
import com.example.labapp.domain.repository.FavoritesRepository

class ToggleFavoriteUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    suspend operator fun invoke(car: Car): Boolean {
        return if (favoritesRepository.isFavorite(car.id)) {
            favoritesRepository.remove(car.id)
            false
        } else {
            favoritesRepository.add(car)
            true
        }
    }
}
