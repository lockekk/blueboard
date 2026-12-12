package io.github.lockekk.blueboard.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.lockekk.blueboard.domain.entities.DeviceEntity
import io.github.lockekk.blueboard.domain.entities.DeviceFilter
import io.github.lockekk.blueboard.domain.usecases.DeviceDiscoveryUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DeviceDiscoveryViewModel(
    private val useCase: DeviceDiscoveryUseCase
): ViewModel() {

    // ---- Connection ----

    fun connectDevice(macAddress: String): Boolean = useCase.connectDevice(macAddress)

    fun disconnectDevice(): Boolean = useCase.disconnectDevice()

    // ---- Discover Devices ----

    val scannedDevices: SnapshotStateList<DeviceEntity> get() = useCase.getScannedDevices()

    /** The filter on the found devices. */
    var deviceFilter by mutableStateOf(DeviceFilter())

    fun registerBluetoothScannerReceiver() {
        useCase.registerBluetoothScannerReceiver()
    }

    fun unregisterBluetoothScannerReceiver() {
        useCase.unregisterBluetoothScannerReceiver()
    }

    private val _isDiscoveringFlow: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isDiscoveringFlow: StateFlow<Boolean> = _isDiscoveringFlow

    private var startDiscoveryJob: Job? = null

    fun startDiscovery() {
        startDiscoveryJob?.cancel()
        useCase.cancelDiscovery()
        useCase.startDiscovery()
        _isDiscoveringFlow.value = true
        startDiscoveryJob = viewModelScope.launch {
            delay(12000L)
            cancelDiscovery()
        }
    }

    fun cancelDiscovery() {
        useCase.cancelDiscovery()
        _isDiscoveringFlow.value = false
    }
}