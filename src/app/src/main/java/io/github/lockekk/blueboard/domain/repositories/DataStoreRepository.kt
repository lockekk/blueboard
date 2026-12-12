package io.github.lockekk.blueboard.domain.repositories

import io.github.lockekk.blueboard.domain.entities.remoteInput.PhysicalVolumeButtonAction
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.DirectInputCommitTrigger
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.KeyboardLanguage
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.RemoteOsType
import io.github.lockekk.blueboard.domain.entities.settings.AppearanceSettings
import io.github.lockekk.blueboard.domain.entities.settings.RemoteSettings
import io.github.lockekk.blueboard.domain.entities.settings.ThemeEntity
import kotlinx.coroutines.flow.Flow

interface DataStoreRepository {

    // ---- Appearance ----

    val appearanceSettingsFlow: Flow<AppearanceSettings>

    suspend fun saveTheme(themeEntity: ThemeEntity)

    suspend fun saveUseDynamicColors(useDynamicColors: Boolean)

    suspend fun saveUseBlackColorForDarkTheme(useBlackColorForDarkTheme: Boolean)

    suspend fun saveUseFullScreen(useFullScreen: Boolean)

    // ---- Remote ----

    val remoteSettingsFlow: Flow<RemoteSettings>

    suspend fun saveMouseSpeed(mouseSpeed: Float)

    suspend fun saveMouseScrollSpeed(scrollSpeed: Float)

    suspend fun saveInvertMouseScrollingDirection(invertScrollingDirection: Boolean)

    suspend fun saveUseGyroscope(useGyroscope: Boolean)

    suspend fun saveKeyboardLanguage(language: KeyboardLanguage)

    suspend fun saveMustClearInputField(mustClearInputField: Boolean)

    suspend fun saveRemoteOsType(remoteOsType: RemoteOsType)

    suspend fun saveDirectMode(deviceAddress: String, enabled: Boolean)
    suspend fun saveRemoteOsTypeForDevice(deviceAddress: String, remoteOsType: RemoteOsType)

    suspend fun saveDirectInputCommitTriggers(triggers: Set<DirectInputCommitTrigger>)

    suspend fun savePhysicalVolumeUpButtonAction(physicalVolumeButtonAction: PhysicalVolumeButtonAction)

    suspend fun savePhysicalVolumeDownButtonAction(physicalVolumeButtonAction: PhysicalVolumeButtonAction)

    // ---- Others ----

    fun getFavoriteDevices(): Flow<List<String>>
    suspend fun saveFavoriteDevices(macAddresses: List<String>)

    fun getAutoConnectDeviceAddressFlow(): Flow<String>
    suspend fun saveAutoConnectDeviceAddress(macAddress: String)

    fun hideBluetoothActivationButton(): Flow<Boolean>
    suspend fun saveHideBluetoothActivationButton(hide: Boolean)
}