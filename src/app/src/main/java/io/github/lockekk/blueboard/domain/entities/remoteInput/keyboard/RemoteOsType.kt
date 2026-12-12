package io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard

import androidx.annotation.StringRes
import io.github.lockekk.blueboard.R

/** The operating system of the remote device. It decides which keys the keyboard shortcuts use. */
enum class RemoteOsType(@param:StringRes val label: Int, val usesCommandKey: Boolean) {
    WINDOWS(R.string.os_windows, false),
    LINUX(R.string.os_linux, false),
    ANDROID(R.string.os_android, false),
    MACOS(R.string.os_macos, true),
    IOS(R.string.os_ios, true)
}
