package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.OnboardingRepository

class IsOnboardingCompletedUseCase(
    private val onboardingRepository: OnboardingRepository
) {
    operator fun invoke(): Boolean = onboardingRepository.isOnboardingCompleted()
}
