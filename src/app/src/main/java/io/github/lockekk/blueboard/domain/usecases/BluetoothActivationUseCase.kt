package io.github.lockekk.blueboard.domain.usecases

import io.github.lockekk.blueboard.domain.repositories.DataStoreRepository
import kotlinx.coroutines.flow.Flow

class BluetoothActivationUseCase(
    private val dataStoreRepository: DataStoreRepository
) {
    fun hideBluetoothActivationButton(): Flow<Boolean> = dataStoreRepository.hideBluetoothActivationButton()
}