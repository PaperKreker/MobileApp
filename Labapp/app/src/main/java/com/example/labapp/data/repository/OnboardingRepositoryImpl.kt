package com.example.labapp.data.repository

import com.example.labapp.data.source.OnboardingLocalDataSource
import com.example.labapp.domain.repository.OnboardingRepository

class OnboardingRepositoryImpl(
    private val localDataSource: OnboardingLocalDataSource
) : OnboardingRepository {

    override fun isOnboardingCompleted(): Boolean = localDataSource.isOnboardingCompleted()

    override fun completeOnboarding() = localDataSource.setOnboardingCompleted()
}
