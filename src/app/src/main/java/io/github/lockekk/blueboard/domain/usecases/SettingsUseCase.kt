package io.github.lockekk.blueboard.domain.usecases

import io.github.lockekk.blueboard.domain.entities.remoteInput.PhysicalVolumeButtonAction
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.DirectInputCommitTrigger
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.KeyboardLanguage
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.RemoteOsType
import io.github.lockekk.blueboard.domain.entities.settings.AppearanceSettings
import io.github.lockekk.blueboard.domain.entities.settings.RemoteSettings
import io.github.lockekk.blueboard.domain.entities.settings.ThemeEntity
import io.github.lockekk.blueboard.domain.repositories.DataStoreRepository
import kotlinx.coroutines.flow.Flow

class SettingsUseCase(private val dataStoreRepository: DataStoreRepository) {

    // ---- Appearance ----

    val appearanceSettingsFlow: Flow<AppearanceSettings>
        get() = dataStoreRepository.appearanceSettingsFlow

    suspend fun saveTheme(themeEntity: ThemeEntity) {
        dataStoreRepository.saveTheme(themeEntity)
    }

    suspend fun saveUseDynamicColors(useDynamicColors: Boolean) {
        dataStoreRepository.saveUseDynamicColors(useDynamicColors)
    }

    suspend fun saveUseBlackColorForDarkTheme(useBlackColorForDarkTheme: Boolean) {
        dataStoreRepository.saveUseBlackColorForDarkTheme(useBlackColorForDarkTheme)
    }

    suspend fun saveUseFullScreen(useFullScreen: Boolean) {
        dataStoreRepository.saveUseFullScreen(useFullScreen)
    }

    // ---- Remote ----

    val remoteSettingsFlow: Flow<RemoteSettings>
        get() = dataStoreRepository.remoteSettingsFlow

    suspend fun saveMouseSpeed(mouseSpeed: Float) {
        dataStoreRepository.saveMouseSpeed(mouseSpeed)
    }

    suspend fun saveMouseScrollSpeed(scrollSpeed: Float) {
        dataStoreRepository.saveMouseScrollSpeed(scrollSpeed)
    }

    suspend fun saveInvertMouseScrollingDirection(invertScrollingDirection: Boolean) {
        dataStoreRepository.saveInvertMouseScrollingDirection(invertScrollingDirection)
    }

    suspend fun saveUseGyroscope(useGyroscope: Boolean) {
        dataStoreRepository.saveUseGyroscope(useGyroscope)
    }

    suspend fun saveKeyboardLanguage(language: KeyboardLanguage) {
        dataStoreRepository.saveKeyboardLanguage(language)
    }

    suspend fun saveRemoteOsType(remoteOsType: RemoteOsType) {
        dataStoreRepository.saveRemoteOsType(remoteOsType)
    }

    suspend fun saveDirectInputCommitTriggers(triggers: Set<DirectInputCommitTrigger>) {
        dataStoreRepository.saveDirectInputCommitTriggers(triggers)
    }

    suspend fun saveMustClearInputField(mustClearInputField: Boolean) {
        dataStoreRepository.saveMustClearInputField(mustClearInputField)
    }

    suspend fun savePhysicalVolumeUpButtonAction(physicalVolumeButtonAction: PhysicalVolumeButtonAction) {
        dataStoreRepository.savePhysicalVolumeUpButtonAction(physicalVolumeButtonAction)
    }

    suspend fun savePhysicalVolumeDownButtonAction(physicalVolumeButtonAction: PhysicalVolumeButtonAction) {
        dataStoreRepository.savePhysicalVolumeDownButtonAction(physicalVolumeButtonAction)
    }

    // ---- Others ----

    fun hideBluetoothActivationButton(): Flow<Boolean> = dataStoreRepository.hideBluetoothActivationButton()
    suspend fun saveHideBluetoothActivationButton(hide: Boolean) {
        dataStoreRepository.saveHideBluetoothActivationButton(hide)
    }
}