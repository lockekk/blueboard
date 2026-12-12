package io.github.lockekk.blueboard.domain.entities

/** Filters the devices found while pairing. */
data class DeviceFilter(
    /** Keeps devices whose name contains this text, ignoring case. Blank keeps all. */
    val name: String = "",
    /** Hides devices that did not report a name. */
    val hideUnnamed: Boolean = false,
    /** Hides devices weaker than this many dBm. [RSSI_ANY] turns it off. */
    val minRssi: Int = RSSI_ANY
) {
    val isActive: Boolean get() = name.isNotBlank() || hideUnnamed || minRssi > RSSI_ANY

    fun matches(device: DeviceEntity): Boolean {
        if (hideUnnamed && !device.isNameKnown) return false
        if (name.isNotBlank() && (!device.isNameKnown || !device.name.contains(name.trim(), ignoreCase = true))) return false
        // A device without a reading can't be judged, so it stays.
        if (minRssi > RSSI_ANY && device.rssi != null && device.rssi < minRssi) return false
        return true
    }

    companion object {
        const val RSSI_ANY = -100
        const val RSSI_STRONGEST = -30
    }
}
