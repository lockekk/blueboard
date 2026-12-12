package io.github.lockekk.blueboard.domain.entities.settings

import io.github.lockekk.blueboard.common.utils.DEFAULT_THEME
import io.github.lockekk.blueboard.common.utils.DEFAULT_USE_BLACK_COLOR_FOR_DARK_THEME
import io.github.lockekk.blueboard.common.utils.DEFAULT_USE_FULL_SCREEN
import io.github.lockekk.blueboard.common.utils.isDynamicColorsAvailable

data class AppearanceSettings(
    val theme: ThemeEntity = DEFAULT_THEME,
    val useDynamicColors: Boolean = isDynamicColorsAvailable(),
    val useBlackColorForDarkTheme: Boolean = DEFAULT_USE_BLACK_COLOR_FOR_DARK_THEME,
    val useFullScreen: Boolean = DEFAULT_USE_FULL_SCREEN
)