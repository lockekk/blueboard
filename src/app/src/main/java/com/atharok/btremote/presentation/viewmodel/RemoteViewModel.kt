package com.atharok.btremote.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atharok.btremote.common.utils.KEYBOARD_REPORT_ID
import com.atharok.btremote.common.utils.MOUSE_REPORT_ID
import com.atharok.btremote.common.utils.REMOTE_INPUT_NONE
import com.atharok.btremote.common.utils.REMOTE_REPORT_ID
import com.atharok.btremote.domain.entities.remoteInput.MouseAction
import com.atharok.btremote.domain.entities.remoteInput.keyboard.RemoteOsType
import com.atharok.btremote.domain.entities.remoteInput.keyboard.virtualKeyboard.VirtualKeyboardLayout
import com.atharok.btremote.domain.entities.settings.RemoteSettings
import com.atharok.btremote.domain.usecases.RemoteUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class RemoteViewModel(
    private val useCase: RemoteUseCase
): ViewModel() {

    // ---- Settings ----

    val remoteSettingsFlow: Flow<RemoteSettings> = useCase.remoteSettingsFlow

    // ---- Connection ----

    fun disconnectDevice(): Boolean = useCase.disconnectDevice()

    // ---- Send ----

    fun sendReport(id: Int, bytes: ByteArray): Boolean {
        return useCase.sendReport(id, bytes)
    }

    // Remote
    val sendRemoteReport: (ByteArray) -> Unit = { bytes -> sendReport(REMOTE_REPORT_ID, bytes) }

    fun toggleIPadKeyboard() {
        // Apple maps Consumer AL Keyboard Layout (0x01AE) to the onscreen keyboard.
        sendRemoteReport(byteArrayOf(0xAE.toByte(), 0x01))
        sendRemoteReport(REMOTE_INPUT_NONE)
    }

    // Mouse
    val sendMouseReport: (MouseAction, Float, Float, Float) -> Unit = { input, x, y, wheel ->
        val xInt = x.roundToInt().coerceIn(-127, 127)
        val yInt = y.roundToInt().coerceIn(-127, 127)
        val bytes: ByteArray = byteArrayOf(input.byte, xInt.toByte(), yInt.toByte(), wheel.roundToInt().toByte())
        sendReport(MOUSE_REPORT_ID, bytes)
    }

    // Keyboard
    val sendKeyboardReport: (ByteArray) -> Unit = { bytes -> sendReport(KEYBOARD_REPORT_ID, bytes) }

    // Text (Keyboard)
    val keyboardInput = KeyboardInputState()

    private var sendTextJob: Job? = null
    val sendTextReport: (String, VirtualKeyboardLayout, Boolean, Boolean) -> Unit = { text, virtualKeyboardLayout, shouldSendEnter, clearInput ->
        if(sendTextJob?.isActive != true) {
            keyboardInput.beginSending(text)
            sendTextJob = viewModelScope.launch(Dispatchers.Default) {
                var success = false
                try {
                    success = useCase.sendTextReport(text, virtualKeyboardLayout, shouldSendEnter) {
                        keyboardInput.sentCount = it
                    }
                } finally {
                    keyboardInput.finishSending(text, success, clearInput)
                }
            }
        }
    }

    fun saveDirectMode(deviceAddress: String, enabled: Boolean) {
        if (deviceAddress.isEmpty()) return
        viewModelScope.launch { useCase.saveDirectMode(deviceAddress, enabled) }
    }

    // Shortcuts
    /** Saves the OS of the connected device. Without a known address it changes the default. */
    fun saveRemoteOsType(deviceAddress: String, remoteOsType: RemoteOsType) {
        viewModelScope.launch {
            if (deviceAddress.isNotEmpty()) useCase.saveRemoteOsTypeForDevice(deviceAddress, remoteOsType)
            else useCase.saveRemoteOsType(remoteOsType)
        }
    }
}