package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.FavoritesRepository

class GetFavoritesUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    suspend operator fun invoke() = favoritesRepository.getFavorites()
}
