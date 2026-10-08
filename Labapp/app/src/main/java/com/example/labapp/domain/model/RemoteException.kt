package com.example.labapp.domain.model

class RemoteException(val error: RemoteError, cause: Throwable? = null) : Exception(error.name, cause)
