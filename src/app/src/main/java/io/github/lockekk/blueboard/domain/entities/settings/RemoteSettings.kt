package io.github.lockekk.blueboard.domain.entities.settings

import io.github.lockekk.blueboard.common.utils.DEFAULT_DIRECT_INPUT_COMMIT_TRIGGERS
import io.github.lockekk.blueboard.common.utils.DEFAULT_KEYBOARD_LANGUAGE
import io.github.lockekk.blueboard.common.utils.DEFAULT_MOUSE_SCROLL_SPEED
import io.github.lockekk.blueboard.common.utils.DEFAULT_MOUSE_SPEED
import io.github.lockekk.blueboard.common.utils.DEFAULT_MUST_CLEAR_INPUT_FIELD
import io.github.lockekk.blueboard.common.utils.DEFAULT_REMOTE_OS_TYPE
import io.github.lockekk.blueboard.common.utils.DEFAULT_SHOULD_INVERT_MOUSE_SCROLLING_DIRECTION
import io.github.lockekk.blueboard.common.utils.DEFAULT_USE_GYROSCOPE
import io.github.lockekk.blueboard.domain.entities.remoteInput.PhysicalVolumeButtonAction
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.DirectInputCommitTrigger
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.KeyboardLanguage
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.RemoteOsType

data class RemoteSettings(
    // ---- Mouse ----
    val mouseSpeed: Float = DEFAULT_MOUSE_SPEED,
    val mouseScrollSpeed: Float = DEFAULT_MOUSE_SCROLL_SPEED,
    val shouldInvertMouseScrollingDirection: Boolean = DEFAULT_SHOULD_INVERT_MOUSE_SCROLLING_DIRECTION,
    val useGyroscope: Boolean = DEFAULT_USE_GYROSCOPE,

    // ---- Keyboard ----
    val keyboardLanguage: KeyboardLanguage = DEFAULT_KEYBOARD_LANGUAGE,
    val mustClearInputField: Boolean = DEFAULT_MUST_CLEAR_INPUT_FIELD,
    val remoteOsType: RemoteOsType = DEFAULT_REMOTE_OS_TYPE,
    val directModeDevices: Set<String> = emptySet(),
    val remoteOsTypeByDevice: Map<String, RemoteOsType> = emptyMap(),
    val directInputCommitTriggers: Set<DirectInputCommitTrigger> = DEFAULT_DIRECT_INPUT_COMMIT_TRIGGERS,

    // ---- Remote ----
    val physicalVolumeUpButtonAction: PhysicalVolumeButtonAction = PhysicalVolumeButtonAction.DEFAULT,
    val physicalVolumeDownButtonAction: PhysicalVolumeButtonAction = PhysicalVolumeButtonAction.DEFAULT
)