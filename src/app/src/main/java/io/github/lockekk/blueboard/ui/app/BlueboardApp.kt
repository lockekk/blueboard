package io.github.lockekk.blueboard.ui.app

import android.bluetooth.BluetoothHidDevice
import android.content.Context
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import io.github.lockekk.blueboard.common.extensions.getActivity
import io.github.lockekk.blueboard.common.utils.arePermissionsGranted
import io.github.lockekk.blueboard.common.utils.bluetoothConnectPermissions
import io.github.lockekk.blueboard.common.utils.bluetoothScanPermissions
import io.github.lockekk.blueboard.domain.entities.DeviceHidConnectionState
import io.github.lockekk.blueboard.domain.entities.settings.AppearanceSettings
import io.github.lockekk.blueboard.presentation.services.BluetoothHidService
import io.github.lockekk.blueboard.presentation.viewmodel.AppScopeViewModel
import io.github.lockekk.blueboard.ui.components.CheckBluetoothStateChanged
import io.github.lockekk.blueboard.ui.components.OnLifecycleEvent
import io.github.lockekk.blueboard.ui.navigation.AppNavDestination
import io.github.lockekk.blueboard.ui.navigation.AppNavHost
import io.github.lockekk.blueboard.ui.navigation.navigateTo
import io.github.lockekk.blueboard.ui.screens.BluetoothActivationScreen
import io.github.lockekk.blueboard.ui.screens.BluetoothNotSupportScreen
import io.github.lockekk.blueboard.ui.screens.BluetoothPermissionsScreen
import io.github.lockekk.blueboard.ui.screens.DeviceDiscoveryScreen
import io.github.lockekk.blueboard.ui.screens.DevicesSelectionScreen
import io.github.lockekk.blueboard.ui.screens.RemoteScreen
import io.github.lockekk.blueboard.ui.screens.SettingsScreen
import io.github.lockekk.blueboard.ui.screens.ThirdLibrariesScreen
import io.github.lockekk.blueboard.ui.theme.BlueboardTheme
import io.github.lockekk.blueboard.ui.theme.surfaceElevationLow
import org.koin.androidx.compose.koinViewModel

@Composable
fun BlueboardApp(
    navController: NavHostController = rememberNavController(),
    appScopeViewModel: AppScopeViewModel = koinViewModel(),
    navigateToSettings: () -> Unit = {
        navController.navigateTo(AppNavDestination.SettingsDestination.route)
    },
    context: Context = LocalContext.current
) {
    val appearance by appScopeViewModel.appearanceSettingsFlow
        .collectAsStateWithLifecycle(AppearanceSettings())

    BlueboardTheme(
        appearance = appearance
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            tonalElevation = surfaceElevationLow()
        ) {
            if(!appScopeViewModel.isBluetoothSupported) {
                BluetoothNotSupportScreen()
            } else {

                val isBluetoothServiceRunning: Boolean by appScopeViewModel.isBluetoothServiceRunning.collectAsStateWithLifecycle()
                val isBluetoothHidProfileRegistered: Boolean by appScopeViewModel.isBluetoothHidProfileRegistered.collectAsStateWithLifecycle()
                val bluetoothDeviceHidConnectionState: DeviceHidConnectionState by appScopeViewModel.deviceHidConnectionState.collectAsStateWithLifecycle()

                var isBluetoothEnabled: Boolean by remember { mutableStateOf(appScopeViewModel.isBluetoothEnabled) }

                CheckBluetoothStateChanged(
                    isBluetoothEnabled = isBluetoothEnabled,
                    onBluetoothEnabledChanged = { isBluetoothEnabled = it }
                )

                LaunchedEffect(isBluetoothEnabled) {
                    if (!isBluetoothEnabled) {
                        BluetoothHidService.stop(context)
                        navController.popBackStack(
                            route = AppNavDestination.BluetoothActivationDestination.route,
                            inclusive = false
                        )
                    }
                }

                LaunchedEffect(bluetoothDeviceHidConnectionState) {
                    if(bluetoothDeviceHidConnectionState.state == BluetoothHidDevice.STATE_DISCONNECTED &&
                        navController.currentDestination?.route != AppNavDestination.DeviceSelectionDestination.route &&
                        navController.currentDestination?.route != AppNavDestination.DeviceDiscoveryDestination.route
                        ) {
                        navController.popBackStack(
                            route = AppNavDestination.DeviceSelectionDestination.route,
                            inclusive = false
                        )
                    }
                }

                // ---- NavHost ----

                AppNavHost(
                    navController = navController,

                    startDestination = remember {
                        if(arePermissionsGranted(context, bluetoothConnectPermissions))
                            AppNavDestination.BluetoothActivationDestination.route
                        else
                            AppNavDestination.BluetoothPermissionsDestination.route
                    },

                    bluetoothPermissionsScreen = {
                        BluetoothPermissionsScreen(
                            permissions = bluetoothConnectPermissions,
                            arePermissionsGranted = arePermissionsGranted(
                                context = context,
                                permissions = bluetoothConnectPermissions
                            ),
                            onPermissionsGranted = {
                                navController.navigate(AppNavDestination.BluetoothActivationDestination.route) {
                                    popUpTo(0) {
                                        this.saveState = false
                                    }
                                    launchSingleTop = true
                                }
                            },
                            navigateToSettings = navigateToSettings,
                            modifier = Modifier
                        )
                    },

                    settingsScreen = {
                        SettingsScreen(
                            navigateUp = { navController.navigateUp() },
                            navigateToThirdLibrariesScreen = {
                                navController.navigateTo(AppNavDestination.ThirdLibrariesDestination.route)
                            },
                            modifier = Modifier
                        )
                    },

                    thirdLibrariesScreen = {
                        ThirdLibrariesScreen(
                            navigateUp = { navController.navigateUp() },
                            modifier = Modifier
                        )
                    },

                    bluetoothActivationScreen = {
                        BluetoothActivationScreen(
                            isBluetoothEnabled = isBluetoothEnabled,
                            navigateToBluetoothDeviceSelectionScreen = {
                                navController.navigateTo(AppNavDestination.DeviceSelectionDestination.route)
                            },
                            navigateToSettings = navigateToSettings
                        )
                    },

                    deviceSelectionScreen = {
                        DevicesSelectionScreen(
                            isBluetoothEnabled = isBluetoothEnabled,
                            isBluetoothServiceRunning = isBluetoothServiceRunning,
                            isBluetoothHidProfileRegistered = isBluetoothHidProfileRegistered,
                            bluetoothDeviceHidConnectionState = bluetoothDeviceHidConnectionState,
                            closeApp = { context.getActivity()?.moveTaskToBack(true) },
                            navigateToRemoteScreen = {
                                navController.navigateTo(AppNavDestination.RemoteDestination.route)
                            },
                            navigateToDeviceDiscoveryScreen = {
                                navController.navigateTo(AppNavDestination.DeviceDiscoveryDestination.route)
                            },
                            navigateToSettings = navigateToSettings,
                            modifier = Modifier
                        )
                    },

                    deviceDiscoveryScreen = {
                        DeviceDiscoveryScreen(
                            permissions = bluetoothScanPermissions,
                            arePermissionsGranted = arePermissionsGranted(
                                context = context,
                                permissions = bluetoothScanPermissions
                            ),
                            isBluetoothServiceRunning = isBluetoothServiceRunning,
                            bluetoothDeviceHidConnectionState = bluetoothDeviceHidConnectionState,
                            navigateUp = { navController.navigateUp() },
                            navigateToRemoteScreen = {
                                navController.navigateTo(AppNavDestination.RemoteDestination.route)
                            },
                            navigateToSettings = navigateToSettings,
                            modifier = Modifier
                        )
                    },

                    remoteScreen = {
                        RemoteScreen(
                            bluetoothDeviceHidConnectionState = bluetoothDeviceHidConnectionState,
                            closeApp = { context.getActivity()?.moveTaskToBack(true) },
                            navigateToSettings = navigateToSettings,
                            modifier = Modifier
                        )
                    },
                    modifier = Modifier.windowInsetsPadding(WindowInsets.displayCutout.exclude(WindowInsets.systemBars))
                )

                // ---- Lifecycle ----

                OnLifecycleEvent { _, event ->
                    // If the app goes into the background
                    if(event == Lifecycle.Event.ON_STOP) {
                        // If we are in the device selection view
                        if(navController.currentDestination?.route == AppNavDestination.DeviceSelectionDestination.route) {
                            if(isBluetoothServiceRunning) {
                                BluetoothHidService.stop(context)
                            }
                        }
                    }
                }
            }
        }
    }
}