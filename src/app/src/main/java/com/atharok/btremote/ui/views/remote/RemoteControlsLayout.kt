package com.atharok.btremote.ui.views.remote

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.atharok.btremote.R
import com.atharok.btremote.common.utils.REMOTE_INPUT_NONE
import com.atharok.btremote.domain.entities.remoteInput.RemoteButtonProperties
import com.atharok.btremote.domain.entities.remoteInput.keyboard.KeyboardShortcut
import com.atharok.btremote.domain.entities.remoteInput.keyboard.RemoteOsType
import com.atharok.btremote.ui.components.customButtons.RemoteIconSurfaceButton

private val mediaAndVolumeButtons = listOf(
    RemoteButtonProperties.PreviousTrackButton,
    RemoteButtonProperties.PlayPauseButton,
    RemoteButtonProperties.NextTrackButton,
    RemoteButtonProperties.VolumeMuteButton,
    RemoteButtonProperties.VolumeDownButton,
    RemoteButtonProperties.VolumeUpButton
)

private val brightnessButtons = listOf(
    RemoteButtonProperties.BrightnessDownButton,
    RemoteButtonProperties.BrightnessUpButton
)

private val shortcuts = listOf(KeyboardShortcut.GO_HOME, KeyboardShortcut.SWITCH_APP)

/** The keys an iPad or Mac reacts to, in two short rows that sit above the touchpad. */
@Composable
fun RemoteControlsLayout(
    remoteOsType: RemoteOsType,
    sendRemoteKeyReport: (ByteArray) -> Unit,
    sendKeyboardKeyReport: (ByteArray) -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = dimensionResource(id = R.dimen.padding_small)
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            mediaAndVolumeButtons.forEach { properties ->
                RemoteIconSurfaceButton(
                    properties = properties,
                    sendKeyReport = sendRemoteKeyReport,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = shape,
                    iconFillFraction = 0.5f
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            brightnessButtons.forEach { properties ->
                RemoteIconSurfaceButton(
                    properties = properties,
                    sendKeyReport = sendRemoteKeyReport,
                    modifier = Modifier.width(56.dp).height(44.dp),
                    shape = shape,
                    iconFillFraction = 0.55f
                )
            }

            shortcuts.forEach { shortcut ->
                AssistChip(
                    onClick = {
                        sendKeyboardKeyReport(shortcut.report(remoteOsType))
                        sendKeyboardKeyReport(REMOTE_INPUT_NONE)
                    },
                    label = { Text(stringResource(id = shortcut.label)) }
                )
            }
        }
    }
}
