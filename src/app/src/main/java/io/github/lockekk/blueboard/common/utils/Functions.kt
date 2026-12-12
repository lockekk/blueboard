package io.github.lockekk.blueboard.common.utils

import android.os.Build
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.KeyboardLanguage
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.ArabicVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.BulgarianVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.CzechVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.EnglishUKVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.EnglishUSVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.FrenchVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.GermanVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.GreekVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.HebrewVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.PersianVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.PolishVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.PortugueseBRVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.PortugueseVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.RussianVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.SpanishVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.TurkishVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.UkrainianVirtualKeyboardLayout
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.VirtualKeyboardLayout
import org.koin.mp.KoinPlatform.getKoin

fun isDynamicColorsAvailable(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

fun getKeyboardLayout(language: KeyboardLanguage): VirtualKeyboardLayout {
    return when(language) {
        KeyboardLanguage.ENGLISH_US -> getKoin().get<EnglishUSVirtualKeyboardLayout>()
        KeyboardLanguage.ENGLISH_UK -> getKoin().get<EnglishUKVirtualKeyboardLayout>()
        KeyboardLanguage.SPANISH -> getKoin().get<SpanishVirtualKeyboardLayout>()
        KeyboardLanguage.FRENCH -> getKoin().get<FrenchVirtualKeyboardLayout>()
        KeyboardLanguage.GERMAN -> getKoin().get<GermanVirtualKeyboardLayout>()
        KeyboardLanguage.RUSSIAN -> getKoin().get<RussianVirtualKeyboardLayout>()
        KeyboardLanguage.CZECH -> getKoin().get<CzechVirtualKeyboardLayout>()
        KeyboardLanguage.POLISH -> getKoin().get<PolishVirtualKeyboardLayout>()
        KeyboardLanguage.PORTUGUESE -> getKoin().get<PortugueseVirtualKeyboardLayout>()
        KeyboardLanguage.BRAZILIAN -> getKoin().get<PortugueseBRVirtualKeyboardLayout>()
        KeyboardLanguage.GREEK -> getKoin().get<GreekVirtualKeyboardLayout>()
        KeyboardLanguage.TURKISH -> getKoin().get<TurkishVirtualKeyboardLayout>()
        KeyboardLanguage.HEBREW -> getKoin().get<HebrewVirtualKeyboardLayout>()
        KeyboardLanguage.BULGARIAN -> getKoin().get<BulgarianVirtualKeyboardLayout>()
        KeyboardLanguage.UKRAINIAN -> getKoin().get<UkrainianVirtualKeyboardLayout>()
        KeyboardLanguage.PERSIAN -> getKoin().get<PersianVirtualKeyboardLayout>()
        KeyboardLanguage.ARABIC -> getKoin().get<ArabicVirtualKeyboardLayout>()
    }
}

fun isMacAddress(macAddress: String): Boolean {
    val regex = "^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$".toRegex()
    return macAddress.matches(regex)
}