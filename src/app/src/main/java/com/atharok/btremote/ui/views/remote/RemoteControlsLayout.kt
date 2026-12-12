package com.atharok.btremote.ui.views.remote

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.atharok.btremote.R
import com.atharok.btremote.common.utils.REMOTE_INPUT_NONE
import com.atharok.btremote.common.utils.icons.ControlIcons
import com.atharok.btremote.domain.entities.remoteInput.RemoteButtonProperties
import com.atharok.btremote.domain.entities.remoteInput.keyboard.KeyboardShortcut
import com.atharok.btremote.domain.entities.remoteInput.keyboard.RemoteOsType
import com.atharok.btremote.ui.components.customButtons.IconSurfaceButton
import com.atharok.btremote.ui.components.customButtons.RawButton

private class ControlKey(val properties: RemoteButtonProperties, val icon: ImageVector)

private val mediaAndVolumeKeys = listOf(
    ControlKey(RemoteButtonProperties.PreviousTrackButton, ControlIcons.Previous),
    ControlKey(RemoteButtonProperties.PlayPauseButton, ControlIcons.PlayPause),
    ControlKey(RemoteButtonProperties.NextTrackButton, ControlIcons.Next),
    ControlKey(RemoteButtonProperties.VolumeDownButton, ControlIcons.VolumeDown),
    ControlKey(RemoteButtonProperties.VolumeUpButton, ControlIcons.VolumeUp),
    ControlKey(RemoteButtonProperties.VolumeMuteButton, ControlIcons.Mute)
)

private val brightnessKeys = listOf(
    ControlKey(RemoteButtonProperties.BrightnessDownButton, ControlIcons.BrightnessDown),
    ControlKey(RemoteButtonProperties.BrightnessUpButton, ControlIcons.BrightnessUp)
)

/** The keys an iPad or Mac reacts to, in two short rows that sit above the touchpad. */
@Composable
fun RemoteControlsLayout(
    remoteOsType: RemoteOsType,
    sendRemoteKeyReport: (ByteArray) -> Unit,
    sendKeyboardKeyReport: (ByteArray) -> Unit,
    toggleIPadKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            mediaAndVolumeKeys.forEach { key ->
                IconSurfaceButton(
                    image = key.icon,
                    contentDescription = stringResource(id = key.properties.stringRes),
                    touchDown = { sendRemoteKeyReport(key.properties.input) },
                    touchUp = { sendRemoteKeyReport(REMOTE_INPUT_NONE) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    iconFillFraction = 0.46f
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            brightnessKeys.forEach { key ->
                PillButton(
                    icon = key.icon,
                    contentDescription = stringResource(id = key.properties.stringRes),
                    touchDown = { sendRemoteKeyReport(key.properties.input) },
                    touchUp = { sendRemoteKeyReport(REMOTE_INPUT_NONE) }
                )
            }

            PillButton(
                icon = ControlIcons.Home,
                contentDescription = stringResource(id = R.string.control_home),
                touchDown = { sendKeyboardKeyReport(KeyboardShortcut.GO_HOME.report(remoteOsType)) },
                touchUp = { sendKeyboardKeyReport(REMOTE_INPUT_NONE) }
            )

            PillButton(
                icon = ControlIcons.Apps,
                contentDescription = stringResource(id = R.string.control_apps),
                touchDown = { sendKeyboardKeyReport(KeyboardShortcut.SWITCH_APP.report(remoteOsType)) },
                touchUp = { sendKeyboardKeyReport(REMOTE_INPUT_NONE) }
            )

            // Shows or hides the iPad's own on-screen keyboard.
            PillButton(
                icon = ControlIcons.Keyboard,
                contentDescription = stringResource(id = R.string.toggle_ipad_keyboard),
                touchDown = toggleIPadKeyboard,
                touchUp = {}
            )
        }
    }
}

/** An outlined pill, 44 dp high, holding one icon. */
@Composable
private fun PillButton(
    icon: ImageVector,
    contentDescription: String,
    touchDown: () -> Unit,
    touchUp: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .height(44.dp)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape)
    ) {
        RawButton(
            touchDown = touchDown,
            touchUp = touchUp,
            shape = shape
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
