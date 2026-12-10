package com.atharok.btremote.ui.screens

import android.bluetooth.BluetoothHidDevice
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atharok.btremote.R
import com.atharok.btremote.common.utils.AppIcons
import com.atharok.btremote.common.utils.arePermissionsGranted
import com.atharok.btremote.domain.entities.DeviceEntity
import com.atharok.btremote.domain.entities.DeviceFilter
import com.atharok.btremote.domain.entities.DeviceHidConnectionState
import com.atharok.btremote.presentation.viewmodel.DeviceDiscoveryViewModel
import com.atharok.btremote.ui.components.AppScaffold
import com.atharok.btremote.ui.components.BasicIconButton
import com.atharok.btremote.ui.components.HelpIconButton
import com.atharok.btremote.ui.components.LoadingDialog
import com.atharok.btremote.ui.components.NavigateUpIconButton
import com.atharok.btremote.ui.components.SettingsIconButton
import com.atharok.btremote.ui.components.TextNormalSecondary
import com.atharok.btremote.ui.views.BluetoothScanningScreenHelpModalBottomSheet
import com.atharok.btremote.ui.views.DeviceItemView
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

@Composable
fun DeviceDiscoveryScreen(
    permissions: Array<String>,
    arePermissionsGranted: Boolean,
    isBluetoothServiceRunning: Boolean,
    bluetoothDeviceHidConnectionState: DeviceHidConnectionState,
    navigateUp: () -> Unit,
    navigateToRemoteScreen: (deviceName: String) -> Unit,
    navigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val permissionState = remember { mutableStateOf(arePermissionsGranted) }

    if(permissionState.value) {
        DeviceDiscoveryScreen(
            isBluetoothServiceRunning = isBluetoothServiceRunning,
            bluetoothDeviceHidConnectionState = bluetoothDeviceHidConnectionState,
            navigateUp = navigateUp,
            navigateToRemoteScreen = navigateToRemoteScreen,
            navigateToSettings = navigateToSettings,
            modifier = modifier
        )
    } else {
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions(),
            onResult = { result: Map<String, Boolean> ->
                val granted = arePermissionsGranted(result)
                if(granted) permissionState.value = true else navigateUp()
            }
        )

        LaunchedEffect(Unit) {
            launcher.launch(permissions)
        }
    }
}

@Composable
private fun DeviceDiscoveryScreen(
    isBluetoothServiceRunning: Boolean,
    bluetoothDeviceHidConnectionState: DeviceHidConnectionState,
    navigateUp: () -> Unit,
    navigateToRemoteScreen: (deviceName: String) -> Unit,
    navigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
    deviceDiscoveryViewModel: DeviceDiscoveryViewModel = koinViewModel()
) {
    val scannedDevices = deviceDiscoveryViewModel.scannedDevices
    val isDiscovering: Boolean by deviceDiscoveryViewModel.isDiscoveringFlow.collectAsStateWithLifecycle()
    var showHelpBottomSheet: Boolean by remember { mutableStateOf(false) }
    var showFilters: Boolean by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(Unit) {
        deviceDiscoveryViewModel.registerBluetoothScannerReceiver()
        deviceDiscoveryViewModel.startDiscovery()
        onDispose {
            deviceDiscoveryViewModel.cancelDiscovery()
            deviceDiscoveryViewModel.unregisterBluetoothScannerReceiver()
        }
    }

    LaunchedEffect(isBluetoothServiceRunning) {
        if(!isBluetoothServiceRunning) {
            navigateUp()
        }
    }

    LaunchedEffect(bluetoothDeviceHidConnectionState.state) {
        if(bluetoothDeviceHidConnectionState.state == BluetoothHidDevice.STATE_CONNECTED) {
            navigateToRemoteScreen(bluetoothDeviceHidConnectionState.deviceName)
        }
    }

    StatelessBluetoothScanningScreen(
        isDiscovering = isDiscovering,
        devices = scannedDevices,
        bluetoothDeviceHidConnectionState = bluetoothDeviceHidConnectionState,
        navigateUp = navigateUp,
        navigateToSettings = navigateToSettings,
        startDiscovery = {
            deviceDiscoveryViewModel.startDiscovery()
        },
        connectToDevice = {
            deviceDiscoveryViewModel.cancelDiscovery()
            deviceDiscoveryViewModel.connectDevice(it)
        },
        disconnectDevice = {
            deviceDiscoveryViewModel.disconnectDevice()
        },
        showHelpBottomSheet = showHelpBottomSheet,
        onShowHelpBottomSheetChanged = { showHelpBottomSheet = it },
        deviceFilter = deviceDiscoveryViewModel.deviceFilter,
        onDeviceFilterChange = { deviceDiscoveryViewModel.deviceFilter = it },
        showFilters = showFilters,
        onShowFiltersChange = { showFilters = it },
        modifier = modifier
    )
}

@Composable
private fun StatelessBluetoothScanningScreen(
    isDiscovering: Boolean,
    devices: List<DeviceEntity>,
    bluetoothDeviceHidConnectionState: DeviceHidConnectionState,
    navigateUp: () -> Unit,
    navigateToSettings: () -> Unit,
    startDiscovery: () -> Unit,
    connectToDevice: (String) -> Unit,
    disconnectDevice: () -> Unit,
    showHelpBottomSheet: Boolean,
    onShowHelpBottomSheetChanged: (Boolean) -> Unit,
    deviceFilter: DeviceFilter,
    onDeviceFilterChange: (DeviceFilter) -> Unit,
    showFilters: Boolean,
    onShowFiltersChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    AppScaffold(
        title = stringResource(id = R.string.pairing_a_device),
        modifier = modifier,
        navigateUp = {
            NavigateUpIconButton(navigateUp)
        },
        topBarActions = {
            BasicIconButton(
                onClick = startDiscovery,
                icon = AppIcons.Refresh,
                contentDescription = stringResource(id = R.string.refresh)
            )
            IconButton(onClick = { onShowFiltersChange(!showFilters) }) {
                Icon(
                    imageVector = AppIcons.FilterList,
                    contentDescription = stringResource(id = R.string.device_filter),
                    // Coloured while a filter is hiding devices, even with the panel closed.
                    tint = if (deviceFilter.isActive) MaterialTheme.colorScheme.primary else LocalContentColor.current
                )
            }
            HelpIconButton(onClick = { onShowHelpBottomSheetChanged(!showHelpBottomSheet) })
            SettingsIconButton(navigateToSettings)
        }
    ) { innerPadding ->

        DiscoveredDevicesListView(
            isDiscovering = isDiscovering,
            devices = devices,
            connectToDevice = connectToDevice,
            deviceFilter = deviceFilter,
            onDeviceFilterChange = onDeviceFilterChange,
            showFilters = showFilters,
            modifier = Modifier,
            contentPadding = innerPadding
        )

        // Dialog / ModalBottomSheet
        when {
            bluetoothDeviceHidConnectionState.state == BluetoothHidDevice.STATE_CONNECTING -> {
                LoadingDialog(
                    title = stringResource(id = R.string.connection),
                    message = stringResource(
                        id = R.string.bluetooth_device_connecting_message,
                        bluetoothDeviceHidConnectionState.deviceName
                    ),
                    buttonText = stringResource(id = android.R.string.cancel),
                    onButtonClick = disconnectDevice
                )
            }
            showHelpBottomSheet -> {
                BluetoothScanningScreenHelpModalBottomSheet(
                    onDismissRequest = { onShowHelpBottomSheetChanged(false) },
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
private fun DiscoveredDevicesListView(
    isDiscovering: Boolean,
    devices: List<DeviceEntity>,
    connectToDevice: (String) -> Unit,
    deviceFilter: DeviceFilter,
    onDeviceFilterChange: (DeviceFilter) -> Unit,
    showFilters: Boolean,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val visibleDevices = devices.filter { deviceFilter.matches(it) }

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(id = R.dimen.padding_max),
                        vertical = dimensionResource(id = R.dimen.padding_normal)
                    )
            ) {
                if(isDiscovering || devices.isNotEmpty()) {
                    Row(
                        modifier = Modifier,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.large_icon_size))
                    ) {
                        TextNormalSecondary(
                            text = stringResource(id = R.string.available_devices),
                        )
                        if(isDiscovering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp
                            )
                        }
                    }
                } else {
                    TextNormalSecondary(
                        text = stringResource(id = R.string.bluetooth_pairing_device_not_found),
                        modifier = Modifier
                    )
                }
            }
        }
        if (showFilters) {
            item {
                DeviceFilterPanel(
                    filter = deviceFilter,
                    onFilterChange = onDeviceFilterChange,
                    shown = visibleDevices.size,
                    total = devices.size,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(id = R.dimen.padding_max),
                            vertical = dimensionResource(id = R.dimen.padding_normal)
                        )
                )
            }
        }
        if (visibleDevices.isEmpty() && devices.isNotEmpty()) {
            item {
                TextNormalSecondary(
                    text = stringResource(id = R.string.device_filter_no_match),
                    modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_max))
                )
            }
        }
        items(visibleDevices, key = { it.macAddress }) { device ->
            DeviceItemView(
                name = device.name,
                macAddress = device.macAddress,
                icon = device.imageVector,
                rssi = device.rssi,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { connectToDevice(device.macAddress) }
                    .padding(dimensionResource(id = R.dimen.padding_max))
            )
        }
    }
}

@Composable
private fun DeviceFilterPanel(
    filter: DeviceFilter,
    onFilterChange: (DeviceFilter) -> Unit,
    shown: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        OutlinedTextField(
            value = filter.name,
            onValueChange = { onFilterChange(filter.copy(name = it)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(stringResource(id = R.string.device_filter_name)) },
            leadingIcon = { Icon(imageVector = AppIcons.Search, contentDescription = null) },
            trailingIcon = {
                if (filter.name.isNotEmpty()) {
                    IconButton(onClick = { onFilterChange(filter.copy(name = "")) }) {
                        Icon(imageVector = AppIcons.Close, contentDescription = null)
                    }
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onFilterChange(filter.copy(hideUnnamed = !filter.hideUnnamed)) },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.device_filter_hide_unnamed),
                style = MaterialTheme.typography.bodyLarge
            )
            Switch(checked = filter.hideUnnamed, onCheckedChange = null)
        }

        Column {
            Text(
                text = if (filter.minRssi > DeviceFilter.RSSI_ANY)
                    stringResource(id = R.string.device_filter_signal_min, filter.minRssi)
                else stringResource(id = R.string.device_filter_signal_any),
                style = MaterialTheme.typography.bodyLarge
            )
            Slider(
                value = filter.minRssi.toFloat(),
                onValueChange = { onFilterChange(filter.copy(minRssi = it.roundToInt())) },
                valueRange = DeviceFilter.RSSI_ANY.toFloat()..DeviceFilter.RSSI_STRONGEST.toFloat(),
                steps = (DeviceFilter.RSSI_STRONGEST - DeviceFilter.RSSI_ANY) / 5 - 1
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextNormalSecondary(text = stringResource(id = R.string.device_filter_count, shown, total))
            if (filter.isActive) {
                TextButton(onClick = { onFilterChange(DeviceFilter()) }) {
                    Text(stringResource(id = R.string.device_filter_reset))
                }
            }
        }
    }
}
