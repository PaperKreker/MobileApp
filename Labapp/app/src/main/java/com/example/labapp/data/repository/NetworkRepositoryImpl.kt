package com.example.labapp.data.repository

import com.example.labapp.data.source.NetworkStatusDataSource
import com.example.labapp.domain.repository.NetworkRepository

class NetworkRepositoryImpl(
    private val networkStatusDataSource: NetworkStatusDataSource
) : NetworkRepository {

    override fun isInternetAvailable(): Boolean = networkStatusDataSource.hasInternetConnection()
}
