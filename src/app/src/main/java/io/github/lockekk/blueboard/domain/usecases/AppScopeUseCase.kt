package io.github.lockekk.blueboard.domain.usecases

import io.github.lockekk.blueboard.domain.entities.DeviceHidConnectionState
import io.github.lockekk.blueboard.domain.entities.settings.AppearanceSettings
import io.github.lockekk.blueboard.domain.repositories.BluetoothRepository
import io.github.lockekk.blueboard.domain.repositories.DataStoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class AppScopeUseCase(
    private val bluetoothRepository: BluetoothRepository,
    private val dataStoreRepository: DataStoreRepository
) {

    // ---- App Appearance ----

    val appearanceSettingsFlow: Flow<AppearanceSettings> get() = dataStoreRepository.appearanceSettingsFlow

    // ---- Connection States ----

    fun isBluetoothSupported(): Boolean {
        return bluetoothRepository.isBluetoothSupported()
    }

    fun isBluetoothEnabled(): Boolean {
        return bluetoothRepository.isBluetoothEnabled()
    }

    fun isBluetoothServiceRunning(): StateFlow<Boolean> {
        return bluetoothRepository.isBluetoothServiceRunning()
    }

    fun isBluetoothHidProfileRegistered(): StateFlow<Boolean> {
        return bluetoothRepository.isBluetoothHidProfileRegistered()
    }

    fun getDeviceHidConnectionState(): StateFlow<DeviceHidConnectionState> {
        return bluetoothRepository.getDeviceHidConnectionState()
    }
}