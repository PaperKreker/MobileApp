package com.example.labapp.domain.usecase

import com.example.labapp.domain.repository.OnboardingRepository

class CompleteOnboardingUseCase(
    private val onboardingRepository: OnboardingRepository
) {
    operator fun invoke() = onboardingRepository.completeOnboarding()
}
