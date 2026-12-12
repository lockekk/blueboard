package io.github.lockekk.blueboard.data.bluetooth

import android.bluetooth.BluetoothAdapter
import android.content.Context
import io.github.lockekk.blueboard.R
import io.github.lockekk.blueboard.common.extensions.unpair
import io.github.lockekk.blueboard.common.utils.checkBluetoothConnectPermission
import io.github.lockekk.blueboard.domain.entities.DeviceEntity
import io.github.lockekk.blueboard.domain.resources.Result

class BluetoothLocalData(
    private val context: Context,
    private val adapter: BluetoothAdapter?
) {

    // ---- Get Bonded Devices ----

    fun getBondedDevices(): List<DeviceEntity> {
        val deviceEntities = mutableListOf<DeviceEntity>()
        if (checkBluetoothConnectPermission(context)) {
            adapter?.bondedDevices?.forEach { device ->
                deviceEntities.add(
                    DeviceEntity(
                        name = device.name ?: "null",
                        macAddress = device.address ?: "null",
                        category = device.bluetoothClass.majorDeviceClass
                    )
                )
            }
        }
        return deviceEntities
    }

    // ---- Unpair ----

    fun unpairDevice(address: String?): Result<Boolean> {
        return if (address == null) {
            Result(
                value = false,
                message = context.getString(R.string.unpair_device_failure)
            )
        } else {
            val isUnpaired = adapter?.getRemoteDevice(address)?.unpair() == true

            val messageRes =
                if (isUnpaired) R.string.unpair_device_successful else R.string.unpair_device_failure

            Result(
                value = isUnpaired,
                message = context.getString(messageRes)
            )
        }
    }
}