package com.example.labapp.data.source

import android.content.Context
import androidx.core.content.edit

class OnboardingLocalDataSource(context: Context) {

    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isOnboardingCompleted(): Boolean =
        preferences.getBoolean(KEY_ONBOARDING_DONE, false)

    fun setOnboardingCompleted() {
        preferences.edit {
            putBoolean(KEY_ONBOARDING_DONE, true)
        }
    }

    private companion object {
        const val PREFS_NAME = "app_prefs"
        const val KEY_ONBOARDING_DONE = "onboarding_done"
    }
}
