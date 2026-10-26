package com.example.labapp.domain.usecase

import com.example.labapp.domain.model.NewCar
import com.example.labapp.domain.model.RemoteError
import com.example.labapp.domain.model.RemoteException
import com.example.labapp.domain.repository.AuthRepository
import com.example.labapp.domain.repository.OwnerCarRepository

class AddOwnerCarUseCase(
    private val authRepository: AuthRepository,
    private val ownerCarRepository: OwnerCarRepository
) {
    suspend operator fun invoke(car: NewCar) {
        val user = authRepository.currentUser() ?: throw RemoteException(RemoteError.UNKNOWN)
        ownerCarRepository.addCar(user.id, car)
    }
}
