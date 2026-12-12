package io.github.lockekk.blueboard.domain.usecases

import androidx.compose.runtime.snapshots.SnapshotStateList
import io.github.lockekk.blueboard.domain.entities.DeviceEntity
import io.github.lockekk.blueboard.domain.repositories.BluetoothRepository

class DeviceDiscoveryUseCase(
    private val bluetoothRepository: BluetoothRepository,
) {

    // ---- Connection ----

    fun connectDevice(deviceAddress: String): Boolean {
        return bluetoothRepository.connectDevice(deviceAddress)
    }

    fun disconnectDevice(): Boolean {
        return bluetoothRepository.disconnectDevice()
    }

    // ---- Discover Devices ----

    fun getScannedDevices(): SnapshotStateList<DeviceEntity> = bluetoothRepository.getScannedDevices()

    fun registerBluetoothScannerReceiver() {
        bluetoothRepository.registerBluetoothScannerReceiver()
    }

    fun unregisterBluetoothScannerReceiver() {
        bluetoothRepository.unregisterBluetoothScannerReceiver()
    }

    fun startDiscovery(): Boolean = bluetoothRepository.startDiscovery()

    fun cancelDiscovery(): Boolean = bluetoothRepository.cancelDiscovery()
}