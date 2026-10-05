package com.example.labapp.domain.repository

interface NetworkRepository {
    fun isInternetAvailable(): Boolean
}
