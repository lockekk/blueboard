package io.github.lockekk.blueboard.ui.screens

import android.bluetooth.BluetoothHidDevice
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.lockekk.blueboard.R
import io.github.lockekk.blueboard.common.utils.AppIcons
import io.github.lockekk.blueboard.common.utils.icons.ControlIcons
import io.github.lockekk.blueboard.common.utils.getKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.DeviceHidConnectionState
import io.github.lockekk.blueboard.domain.entities.remoteInput.PhysicalVolumeButtonAction
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.KeyboardLanguage
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.VirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.settings.RemoteSettings
import io.github.lockekk.blueboard.presentation.services.BluetoothHidService
import io.github.lockekk.blueboard.presentation.viewmodel.RemoteViewModel
import io.github.lockekk.blueboard.ui.components.AppScaffold
import io.github.lockekk.blueboard.ui.components.BasicDropdownMenuItem
import io.github.lockekk.blueboard.ui.components.BasicIconButton
import io.github.lockekk.blueboard.ui.components.FadeAnimatedContent
import io.github.lockekk.blueboard.ui.components.ListDialog
import io.github.lockekk.blueboard.ui.components.LoadingDialog
import io.github.lockekk.blueboard.ui.components.MoreOverflowMenu
import io.github.lockekk.blueboard.ui.components.PhysicalVolumeButtonsHandler
import io.github.lockekk.blueboard.ui.theme.surfaceElevationMedium
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.DirectInputCommitTrigger
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.RemoteOsType
import io.github.lockekk.blueboard.presentation.viewmodel.KeyboardInputState
import io.github.lockekk.blueboard.ui.views.keyboard.VirtualKeyboardModalBottomSheet
import io.github.lockekk.blueboard.ui.views.mouse.MousePadLayout
import io.github.lockekk.blueboard.ui.views.remote.RemoteControlsLayout
import org.koin.androidx.compose.koinViewModel

@Composable
fun RemoteScreen(
    bluetoothDeviceHidConnectionState: DeviceHidConnectionState,
    closeApp: () -> Unit,
    navigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
    remoteViewModel: RemoteViewModel = koinViewModel(),
    context: Context = LocalContext.current
) {
    val remoteSettings by remoteViewModel
        .remoteSettingsFlow.collectAsStateWithLifecycle(RemoteSettings())

    val deviceAddress = bluetoothDeviceHidConnectionState.deviceAddress
    val remoteOsType = remoteSettings.remoteOsTypeByDevice[deviceAddress] ?: remoteSettings.remoteOsType

    // Keyboard
    var isKeyboardVisible: Boolean by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = true, onBack = closeApp)

    PhysicalVolumeButtonsHandler(
        upAction = remoteSettings.physicalVolumeUpButtonAction,
        downAction = remoteSettings.physicalVolumeDownButtonAction,
        remoteViewModel = remoteViewModel
    )

    StatelessRemoteScreen(
        deviceName = bluetoothDeviceHidConnectionState.deviceName,
        topBarActions = {
            TopBarActions(
                navigateToSettings = navigateToSettings,
                remoteOsType = remoteOsType,
                onRemoteOsTypeChange = { remoteViewModel.saveRemoteOsType(deviceAddress, it) },
                disconnectDevice = {
                    remoteViewModel.disconnectDevice()
                },
                isKeyboardVisible = isKeyboardVisible,
                onKeyboardVisibleChanged = { isKeyboardVisible = it },
                toggleIPadKeyboard = remoteViewModel::toggleIPadKeyboard
            )
        },
        remoteLayout = {
            RemoteLayout(
                remoteOsType = remoteOsType,
                sendRemoteKeyReport = remoteViewModel.sendRemoteReport,
                sendKeyboardKeyReport = remoteViewModel.sendKeyboardReport
            )
        },
        navigationLayout = {
            MousePadLayout(
                mouseSpeed = remoteSettings.mouseSpeed,
                scrollSpeed = remoteSettings.mouseScrollSpeed,
                shouldInvertMouseScrollingDirection = remoteSettings.shouldInvertMouseScrollingDirection,
                useGyroscope = remoteSettings.useGyroscope,
                sendMouseInput = remoteViewModel.sendMouseReport,
                modifier = Modifier.fillMaxSize()
            )
        },
        overlayView = {
            // Dialog / ModalBottomSheet
            when {
                bluetoothDeviceHidConnectionState.state == BluetoothHidDevice.STATE_DISCONNECTING -> {
                    LoadingDialog(
                        title = stringResource(id = R.string.connection),
                        message = stringResource(id = R.string.bluetooth_device_disconnecting_message, bluetoothDeviceHidConnectionState.deviceName),
                        buttonText = stringResource(id = R.string.disconnect),
                        onButtonClick = {
                            remoteViewModel.disconnectDevice()
                            BluetoothHidService.stop(context) // force disconnection
                        }
                    )
                }
                isKeyboardVisible -> {
                    KeyboardModalBottomSheet(
                        keyboardLanguage = remoteSettings.keyboardLanguage,
                        mustClearInputField = remoteSettings.mustClearInputField,
                        keyboardInput = remoteViewModel.keyboardInput,
                        remoteOsType = remoteOsType,
                        directInputMode = deviceAddress in remoteSettings.directModeDevices,
                        onDirectInputModeChange = { remoteViewModel.saveDirectMode(deviceAddress, it) },
                        directInputCommitTriggers = remoteSettings.directInputCommitTriggers,
                        sendKeyboardKeyReport = remoteViewModel.sendKeyboardReport,
                        sendTextReport = remoteViewModel.sendTextReport,
                        onShowKeyboardChanged = { isKeyboardVisible = it },
                        toggleIPadKeyboard = remoteViewModel::toggleIPadKeyboard
                    )
                }
            }
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatelessRemoteScreen(
    deviceName: String,
    topBarActions: @Composable (RowScope.() -> Unit),
    remoteLayout: @Composable () -> Unit,
    navigationLayout: @Composable () -> Unit,
    overlayView: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    AppScaffold(
        title = deviceName,
        modifier = modifier,
        scrollBehavior = null,
        topBarActions = topBarActions
    ) { innerPadding ->

        // The controls sit directly above a touchpad that takes the rest of the screen.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.5).dp)
            ) {
                remoteLayout()
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = dimensionResource(id = R.dimen.padding_large))
            ) {
                navigationLayout()
            }
        }

        // Dialog / ModalBottomSheet
        overlayView()
    }
}

@Composable
private fun RemoteLayout(
    remoteOsType: RemoteOsType,
    sendRemoteKeyReport: (ByteArray) -> Unit,
    sendKeyboardKeyReport: (ByteArray) -> Unit
) {
    RemoteControlsLayout(
        remoteOsType = remoteOsType,
        sendRemoteKeyReport = sendRemoteKeyReport,
        sendKeyboardKeyReport = sendKeyboardKeyReport,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun KeyboardModalBottomSheet(
    keyboardLanguage: KeyboardLanguage,
    mustClearInputField: Boolean,
    keyboardInput: KeyboardInputState,
    remoteOsType: RemoteOsType,
    directInputMode: Boolean,
    onDirectInputModeChange: (Boolean) -> Unit,
    directInputCommitTriggers: Set<DirectInputCommitTrigger>,
    sendKeyboardKeyReport: (ByteArray) -> Unit,
    sendTextReport: (String, VirtualKeyboardLayout, Boolean, Boolean) -> Unit,
    onShowKeyboardChanged: (Boolean) -> Unit,
    toggleIPadKeyboard: () -> Unit,
) {
    var virtualKeyboardLayout: VirtualKeyboardLayout by remember {
        mutableStateOf(getKeyboardLayout(keyboardLanguage))
    }

    LaunchedEffect(keyboardLanguage) {
        virtualKeyboardLayout = getKeyboardLayout(keyboardLanguage)
    }

    VirtualKeyboardModalBottomSheet(
        state = keyboardInput,
        sendKeyboardKeyReport = sendKeyboardKeyReport,
        sendTextReport = { text: String, shouldSendEnter: Boolean ->
            sendTextReport(text, virtualKeyboardLayout, shouldSendEnter, mustClearInputField)
        },
        onShowKeyboardBottomSheetChanged = onShowKeyboardChanged,
        virtualKeyboardLayout = virtualKeyboardLayout,
        remoteOsType = remoteOsType,
        directInputMode = directInputMode,
        onDirectInputModeChange = onDirectInputModeChange,
        directInputCommitTriggers = directInputCommitTriggers,
        toggleIPadKeyboard = toggleIPadKeyboard
    )
}

@Composable
private fun TopBarActions(
    remoteOsType: RemoteOsType,
    onRemoteOsTypeChange: (RemoteOsType) -> Unit,
    navigateToSettings: () -> Unit,
    disconnectDevice: () -> Unit,
    isKeyboardVisible: Boolean,
    onKeyboardVisibleChanged: (Boolean) -> Unit,
    toggleIPadKeyboard: () -> Unit,
) {
    // Show or hide the iPad's own on-screen keyboard
    BasicIconButton(
        onClick = toggleIPadKeyboard,
        icon = ControlIcons.Tablet,
        contentDescription = stringResource(id = R.string.toggle_ipad_keyboard)
    )

    // Typing sheet
    BasicIconButton(
        onClick = { onKeyboardVisibleChanged(!isKeyboardVisible) },
        icon = ControlIcons.Keyboard,
        contentDescription = stringResource(id = R.string.keyboard)
    )

    var showOsPicker by rememberSaveable { mutableStateOf(false) }
    if (showOsPicker) {
        ListDialog(
            dialogTitle = stringResource(R.string.connected_device_os),
            items = RemoteOsType.entries.map { stringResource(it.label) },
            defaultItemIndex = RemoteOsType.entries.indexOf(remoteOsType),
            confirmButtonText = stringResource(android.R.string.ok),
            dismissButtonText = stringResource(android.R.string.cancel),
            onConfirmation = { index ->
                onRemoteOsTypeChange(RemoteOsType.entries[index])
                showOsPicker = false
            },
            onDismissRequest = { showOsPicker = false }
        )
    }

    MoreOverflowMenu { closeDropdownMenu: () -> Unit ->

        BasicDropdownMenuItem(
            text = stringResource(R.string.connected_device_os),
            icon = AppIcons.Computer,
            onClick = {
                closeDropdownMenu()
                showOsPicker = true
            }
        )

        // Disconnect
        BasicDropdownMenuItem(
            text = stringResource(id = R.string.disconnect),
            icon = AppIcons.Disconnect,
            onClick = {
                closeDropdownMenu()
                disconnectDevice()
            }
        )

        // Divider
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.padding_medium))
        )

        // Settings
        BasicDropdownMenuItem(
            text = stringResource(id = R.string.settings),
            icon = AppIcons.Settings,
            onClick = {
                closeDropdownMenu()
                navigateToSettings()
            }
        )
    }
}

@Composable
private fun PhysicalVolumeButtonsHandler(
    upAction: PhysicalVolumeButtonAction,
    downAction: PhysicalVolumeButtonAction,
    remoteViewModel: RemoteViewModel
) {
    if(upAction != PhysicalVolumeButtonAction.DEFAULT || downAction != PhysicalVolumeButtonAction.DEFAULT) {
        PhysicalVolumeButtonsHandler(
            onVolumeUpPressed = {
                upAction.doPhysicalVolumeAction {
                    remoteViewModel.sendReport(it.hidReportId, it.pressedBytes)
                }
            },
            onVolumeUpReleased = {
                upAction.doPhysicalVolumeAction {
                    remoteViewModel.sendReport(it.hidReportId, it.releasedBytes)
                }
            },
            onVolumeDownPressed = {
                downAction.doPhysicalVolumeAction {
                    remoteViewModel.sendReport(it.hidReportId, it.pressedBytes)
                }
            },
            onVolumeDownReleased = {
                downAction.doPhysicalVolumeAction {
                    remoteViewModel.sendReport(it.hidReportId, it.releasedBytes)
                }
            }
        )
    }
}

private fun PhysicalVolumeButtonAction.doPhysicalVolumeAction(
    sendReport: (PhysicalVolumeButtonAction) -> Unit
): Boolean {
    return when (this) {
        PhysicalVolumeButtonAction.DEFAULT -> false
        else -> { sendReport(this); true }
    }
}
