package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.NetworkRepository

class CheckInternetConnectionUseCase(
    private val networkRepository: NetworkRepository
) {
    operator fun invoke(): Boolean = networkRepository.isInternetAvailable()
}
