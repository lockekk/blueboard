package io.github.lockekk.blueboard.ui.screens

import android.bluetooth.BluetoothHidDevice
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.lockekk.blueboard.R
import io.github.lockekk.blueboard.common.utils.AppIcons
import io.github.lockekk.blueboard.common.utils.isMacAddress
import io.github.lockekk.blueboard.domain.entities.DeviceEntity
import io.github.lockekk.blueboard.domain.entities.DeviceHidConnectionState
import io.github.lockekk.blueboard.presentation.services.BluetoothHidService
import io.github.lockekk.blueboard.presentation.viewmodel.DeviceSelectionViewModel
import io.github.lockekk.blueboard.ui.components.AppScaffold
import io.github.lockekk.blueboard.ui.components.BasicDropdownMenuItem
import io.github.lockekk.blueboard.ui.components.BasicOverflowMenu
import io.github.lockekk.blueboard.ui.components.DefaultElevatedCard
import io.github.lockekk.blueboard.ui.components.BasicIconButton
import io.github.lockekk.blueboard.ui.components.LoadingDialog
import io.github.lockekk.blueboard.ui.components.SettingsIconButton
import io.github.lockekk.blueboard.ui.components.SimpleDialog
import io.github.lockekk.blueboard.ui.components.TemplateDialog
import io.github.lockekk.blueboard.ui.components.TextLarge
import io.github.lockekk.blueboard.ui.components.TextMedium
import io.github.lockekk.blueboard.ui.components.TextNormal
import io.github.lockekk.blueboard.ui.components.TextNormalSecondary
import io.github.lockekk.blueboard.ui.views.DeviceItemView
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private data class InternalDevice(val name: String, val macAddress: String)

@Composable
fun DevicesSelectionScreen(
    isBluetoothEnabled: Boolean,
    isBluetoothServiceRunning: Boolean,
    isBluetoothHidProfileRegistered: Boolean,
    bluetoothDeviceHidConnectionState: DeviceHidConnectionState,
    closeApp: () -> Unit,
    navigateToRemoteScreen: (deviceName: String) -> Unit,
    navigateToDeviceDiscoveryScreen: () -> Unit,
    navigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DeviceSelectionViewModel = koinViewModel(),
    context: Context = LocalContext.current
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }

    val devices: List<DeviceEntity> by viewModel.devicesFlow.collectAsStateWithLifecycle()
    val autoConnectDeviceAddress: String by viewModel.getAutoConnectDeviceAddressFlow().collectAsStateWithLifecycle("")
    val favoriteDevices: List<String> by viewModel.getFavoriteDevices().collectAsStateWithLifecycle(emptyList())

    var deviceToAutoConnect: InternalDevice? by remember { mutableStateOf(null) }
    var deviceToUnpair: InternalDevice? by remember { mutableStateOf(null) }

    BackHandler(enabled = true, onBack = closeApp)

    // If the service isn't started and Bluetooth is enabled, we start the service.
    LaunchedEffect(isBluetoothServiceRunning) {
        if(!isBluetoothServiceRunning && isBluetoothEnabled) {
            BluetoothHidService.start(context)
        }
    }

    // If a connection has been established with a remote device, we open the remote control view.
    LaunchedEffect(bluetoothDeviceHidConnectionState.state) {
        if(bluetoothDeviceHidConnectionState.state == BluetoothHidDevice.STATE_CONNECTED) {
            navigateToRemoteScreen(bluetoothDeviceHidConnectionState.deviceName)
        }
    }

    // Fetch the device's paired Bluetooth devices.
    LaunchedEffect(Unit) {
        viewModel.findBondedDevices()
    }

    StatelessDevicesSelectionScreen(
        snackbarHostState = snackbarHostState,
        isBluetoothServiceRunning = isBluetoothServiceRunning,

        connectDevice = {
            if(!viewModel.connectDevice(macAddress = it)) {
                viewModel.disconnectDevice()
                viewModel.connectDevice(macAddress = it)
            }
        },
        favoriteDevices = devices.filter { it.macAddress in favoriteDevices },
        nonFavoriteDevices = devices.filter { it.macAddress !in favoriteDevices },
        saveFavoriteDevice = {
            if(favoriteDevices.contains(it)) {
                viewModel.saveFavoriteDevices(favoriteDevices - it)
            } else {
                viewModel.saveFavoriteDevices(favoriteDevices + it)
            }
        },
        autoConnectDeviceAddress = autoConnectDeviceAddress,
        onDeviceToAutoConnectChanged = { deviceToAutoConnect = it },
        onDeviceToUnpairChanged = { deviceToUnpair = it },

        topBarActions = {
            TopBarActions(
                navigateToDeviceDiscoveryScreen = navigateToDeviceDiscoveryScreen,
                navigateToSettings = navigateToSettings
            )
        },

        overlayView = {
            // Dialog / ModalBottomSheet
            when {
                isBluetoothServiceRunning && !isBluetoothHidProfileRegistered -> {
                    SimpleDialog(
                        confirmButtonText = stringResource(id = R.string.retry),
                        dismissButtonText = stringResource(id = R.string.close),
                        onConfirmation = {
                            BluetoothHidService.stop(context) // isBluetoothServiceRunning becomes false, so the service will be restarted via LaunchedEffect(isBluetoothServiceRunning)
                        },
                        onDismissRequest = closeApp,
                        dialogTitle = stringResource(id = R.string.error),
                        dialogText = stringResource(id = R.string.bluetooth_failed_to_register_app_message)
                    )
                }
                bluetoothDeviceHidConnectionState.state == BluetoothHidDevice.STATE_CONNECTING -> {
                    LoadingDialog(
                        title = stringResource(id = R.string.connection),
                        message = stringResource(id = R.string.bluetooth_device_connecting_message, bluetoothDeviceHidConnectionState.deviceName),
                        buttonText = stringResource(id = android.R.string.cancel),
                        onButtonClick = {
                            viewModel.disconnectDevice()
                        }
                    )
                }
                deviceToUnpair != null -> {
                    UnpairDeviceDialog(
                        title = deviceToUnpair?.name ?: "",
                        unpairDevice = {
                            val result = viewModel.unpairDevice(deviceToUnpair?.macAddress)
                            coroutineScope.launch { snackbarHostState.showSnackbar(result.message) }
                            deviceToUnpair = null
                        },
                        onDismissRequest = {
                            deviceToUnpair = null
                        }
                    )
                }
                deviceToAutoConnect != null -> {
                    AutoConnectDeviceDialog(
                        deviceName = deviceToAutoConnect?.name ?: "",
                        deviceAddress = deviceToAutoConnect?.macAddress ?: "",
                        currentAutoConnectDeviceAddress = autoConnectDeviceAddress,
                        saveAutoConnectDeviceAddress = {
                            viewModel.saveAutoConnectDeviceAddress(it)
                            deviceToAutoConnect = null
                        },
                        onDismissRequest = {
                            deviceToAutoConnect = null
                        }
                    )
                }
            }
        },

        modifier = modifier
    )
}

@Composable
private fun StatelessDevicesSelectionScreen(
    snackbarHostState: SnackbarHostState,
    isBluetoothServiceRunning: Boolean,

    connectDevice: (String) -> Unit,
    favoriteDevices: List<DeviceEntity>,
    nonFavoriteDevices: List<DeviceEntity>,
    saveFavoriteDevice: (String) -> Unit,
    autoConnectDeviceAddress: String,
    onDeviceToAutoConnectChanged: (InternalDevice) -> Unit,
    onDeviceToUnpairChanged: (InternalDevice) -> Unit,

    topBarActions: @Composable (RowScope.() -> Unit),
    overlayView: @Composable () -> Unit,

    modifier: Modifier = Modifier
) {
    AppScaffold(
        title = stringResource(id = R.string.devices),
        modifier = modifier,
        topBarActions = topBarActions,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        DevicesListView(
            favoriteDevices = favoriteDevices,
            nonFavoriteDevices = nonFavoriteDevices,
            connectDevice = connectDevice,
            autoConnectDeviceAddress = autoConnectDeviceAddress,
            autoConnect = onDeviceToAutoConnectChanged,
            saveFavoriteDevice = saveFavoriteDevice,
            unpairDevice = onDeviceToUnpairChanged,
            isBluetoothServiceRunning = isBluetoothServiceRunning,
            modifier = Modifier,
            contentPadding = innerPadding
        )

        // Dialog / ModalBottomSheet
        overlayView()
    }
}

@Composable
private fun DevicesListView(
    favoriteDevices: List<DeviceEntity>,
    nonFavoriteDevices: List<DeviceEntity>,
    connectDevice: (String) -> Unit,
    autoConnectDeviceAddress: String,
    autoConnect: (InternalDevice) -> Unit,
    saveFavoriteDevice: (String) -> Unit,
    unpairDevice: (InternalDevice) -> Unit,
    isBluetoothServiceRunning: Boolean,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding
    ) {
        // The card only appears when something is wrong: the HID service is not running.
        if (!isBluetoothServiceRunning) item {
            InfoView(
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.padding_max),
                    vertical = dimensionResource(R.dimen.padding_large)
                )
            )
        }

        // Favorite devices

        if(favoriteDevices.isNotEmpty()) {
            item {
                TextNormalSecondary(
                    text = stringResource(id = R.string.favorites),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(id = R.dimen.padding_max),
                            vertical = dimensionResource(id = R.dimen.padding_normal)
                        )
                )
            }
            items(favoriteDevices) { device ->
                DeviceItemView(
                    name = device.name,
                    macAddress = device.macAddress,
                    icon = device.imageVector,
                    isAutoConnectDeviceAddress = autoConnectDeviceAddress == device.macAddress,
                    autoConnect = { autoConnect(InternalDevice(device.name, device.macAddress)) },
                    isFavoriteDevice = true,
                    onFavoriteDeviceChanged = {
                        saveFavoriteDevice(device.macAddress)
                    },
                    unpair = { unpairDevice(InternalDevice(device.name, device.macAddress)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { connectDevice(device.macAddress) }
                        .padding(dimensionResource(id = R.dimen.padding_max))
                )
            }
        }

        // Non favorite devices

        if(nonFavoriteDevices.isNotEmpty()) {
            item {
                TextNormalSecondary(
                    text = stringResource(id = R.string.paired_devices),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(id = R.dimen.padding_max),
                            vertical = dimensionResource(id = R.dimen.padding_normal)
                        )
                )
            }
            items(nonFavoriteDevices) { device ->
                DeviceItemView(
                    name = device.name,
                    macAddress = device.macAddress,
                    icon = device.imageVector,
                    isAutoConnectDeviceAddress = autoConnectDeviceAddress == device.macAddress,
                    autoConnect = { autoConnect(InternalDevice(device.name, device.macAddress)) },
                    isFavoriteDevice = false,
                    onFavoriteDeviceChanged = {
                        saveFavoriteDevice(device.macAddress)
                    },
                    unpair = { unpairDevice(InternalDevice(device.name, device.macAddress)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { connectDevice(device.macAddress) }
                        .padding(dimensionResource(id = R.dimen.padding_max))
                )
            }
        }

        if(favoriteDevices.isEmpty() && nonFavoriteDevices.isEmpty()) {
            item {
                TextNormalSecondary(
                    text = stringResource(id = R.string.no_device_registered),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(id = R.dimen.padding_max),
                            vertical = dimensionResource(id = R.dimen.padding_normal)
                        )
                )
            }
        }
    }
}

@Composable
private fun InfoView(
    modifier: Modifier = Modifier
) {
    DefaultElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_max)),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            TextNormalSecondary(
                text = stringResource(R.string.help_info_hid_service_not_initialized_message),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun TopBarActions(
    navigateToDeviceDiscoveryScreen: () -> Unit,
    navigateToSettings: () -> Unit
) {
    // The Bluetooth button starts pairing a device directly.
    BasicIconButton(
        onClick = navigateToDeviceDiscoveryScreen,
        icon = AppIcons.BluetoothPairing,
        contentDescription = stringResource(id = R.string.pairing_a_device)
    )
    SettingsIconButton(navigateToSettings)
}

@Composable
private fun UnpairDeviceDialog(
    title: String,
    unpairDevice: () -> Unit,
    onDismissRequest: () -> Unit
) {
    SimpleDialog(
        confirmButtonText = stringResource(id = R.string.unpair),
        dismissButtonText = stringResource(id = android.R.string.cancel),
        onConfirmation = unpairDevice,
        onDismissRequest = onDismissRequest,
        dialogTitle = title,
        dialogText = stringResource(id = R.string.unpair_device_warning_message)
    )
}

@Composable
private fun AutoConnectDeviceDialog(
    deviceName: String,
    deviceAddress: String,
    currentAutoConnectDeviceAddress: String,
    saveAutoConnectDeviceAddress: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val macAddressToAutoConnect: String
    @StringRes val messageRes: Int

    if(deviceAddress == currentAutoConnectDeviceAddress) {
        // Disabled auto connect
        macAddressToAutoConnect = ""
        messageRes = R.string.disabled_automatic_connection_message
    } else {
        // Enabled/Replaced auto connect
        macAddressToAutoConnect = deviceAddress
        messageRes = R.string.enabled_automatic_connection_message
    }

    SimpleDialog(
        confirmButtonText = stringResource(id = android.R.string.ok),
        dismissButtonText = stringResource(id = android.R.string.cancel),
        onConfirmation = {
            saveAutoConnectDeviceAddress(macAddressToAutoConnect)
        },
        onDismissRequest = onDismissRequest,
        dialogTitle = deviceName,
        dialogText = stringResource(messageRes)
    )
}