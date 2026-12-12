package io.github.lockekk.blueboard.data.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import io.github.lockekk.blueboard.common.extensions.parcelable
import io.github.lockekk.blueboard.common.utils.checkBluetoothConnectPermission
import io.github.lockekk.blueboard.common.utils.checkBluetoothScanPermission
import io.github.lockekk.blueboard.domain.entities.DeviceEntity

class BluetoothScanner(
    private val context: Context,
    private val adapter: BluetoothAdapter?
) {
    val scannedDevices = mutableStateListOf<DeviceEntity>()

    // ---- BroadcastReceiver ----

    private val bluetoothScannerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when(intent?.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    intent.parcelable(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)?.let { device: BluetoothDevice ->
                        if(checkBluetoothConnectPermission(this@BluetoothScanner.context)) {
                            val rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE)
                                .toInt()
                                .takeIf { it != Short.MIN_VALUE.toInt() }
                            val entity = DeviceEntity(
                                name = device.name ?: "null",
                                macAddress = device.address ?: "null",
                                category = device.bluetoothClass.majorDeviceClass,
                                rssi = rssi,
                                isNameKnown = device.name != null
                            )
                            val index = scannedDevices.indexOfFirst { it.macAddress == device.address }
                            if (index < 0) {
                                scannedDevices.add(entity)
                            } else if (scannedDevices[index] != entity) {
                                // Seen again: keep the latest signal, and the name if it is known now.
                                scannedDevices[index] = entity
                            }
                        }
                    }
                }
            }
        }
    }

    fun registerBluetoothScannerReceiver() {
        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        context.registerReceiver(bluetoothScannerReceiver, filter)
    }

    fun unregisterBluetoothScannerReceiver() {
        try {
            context.unregisterReceiver(bluetoothScannerReceiver)
        } catch (e: java.lang.RuntimeException) {
            Log.e("unregisterReceiver()", "Receiver already unregister: ${e.message ?: e.toString()}")
        }
    }

    fun startDiscoveryDevices(): Boolean {
        return if (checkBluetoothScanPermission(context)) {
            adapter?.startDiscovery() == true
        } else false
    }

    fun cancelDiscoveryDevices(): Boolean {
        return if (checkBluetoothScanPermission(context)) {
            adapter?.cancelDiscovery() == true
        } else false
    }
}