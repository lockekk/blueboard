package io.github.lockekk.blueboard.domain.entities.settings

import androidx.annotation.StringRes
import io.github.lockekk.blueboard.R

enum class ThemeEntity(@param:StringRes val stringRes: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark)
}