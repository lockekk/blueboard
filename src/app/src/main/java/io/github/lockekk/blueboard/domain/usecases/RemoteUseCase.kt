package io.github.lockekk.blueboard.domain.usecases

import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.RemoteOsType
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.VirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.settings.RemoteSettings
import io.github.lockekk.blueboard.domain.repositories.BluetoothRepository
import io.github.lockekk.blueboard.domain.repositories.DataStoreRepository
import kotlinx.coroutines.flow.Flow

class RemoteUseCase(
    private val bluetoothRepository: BluetoothRepository,
    private val dataStoreRepository: DataStoreRepository
) {

    // ---- Settings ----

    val remoteSettingsFlow: Flow<RemoteSettings> get() = dataStoreRepository.remoteSettingsFlow

    suspend fun saveRemoteOsType(remoteOsType: RemoteOsType) {
        dataStoreRepository.saveRemoteOsType(remoteOsType)
    }

    suspend fun saveDirectMode(deviceAddress: String, enabled: Boolean) {
        dataStoreRepository.saveDirectMode(deviceAddress, enabled)
    }

    suspend fun saveRemoteOsTypeForDevice(deviceAddress: String, remoteOsType: RemoteOsType) {
        dataStoreRepository.saveRemoteOsTypeForDevice(deviceAddress, remoteOsType)
    }

    // ---- Connection ----

    fun disconnectDevice(): Boolean {
        return bluetoothRepository.disconnectDevice()
    }

    // ---- Send ----

    fun sendReport(id: Int, bytes: ByteArray): Boolean {
        return bluetoothRepository.sendReport(id, bytes)
    }

    suspend fun sendTextReport(
        text: String,
        virtualKeyboardLayout: VirtualKeyboardLayout,
        shouldSendEnter: Boolean,
        onProgress: (Int) -> Unit = {}
    ): Boolean {
        return bluetoothRepository.sendTextReport(text, virtualKeyboardLayout, shouldSendEnter, onProgress)
    }
}