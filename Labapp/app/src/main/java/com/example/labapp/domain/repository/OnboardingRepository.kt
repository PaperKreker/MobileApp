package com.example.labapp.domain.repository

interface OnboardingRepository {
    fun isOnboardingCompleted(): Boolean
    fun completeOnboarding()
}
