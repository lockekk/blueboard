package io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard

import androidx.annotation.StringRes
import io.github.lockekk.blueboard.R

/**
 * A keyboard shortcut. [report] gives the HID report [modifier, key] for the remote OS,
 * so "Copy" is Ctrl+C on Windows and Linux but Cmd+C on macOS and iPadOS.
 */
enum class KeyboardShortcut(@param:StringRes val label: Int) {
    COPY(R.string.shortcut_copy),
    CUT(R.string.shortcut_cut),
    PASTE(R.string.shortcut_paste),
    SELECT_ALL(R.string.shortcut_select_all),
    UNDO(R.string.shortcut_undo),
    REDO(R.string.shortcut_redo),
    FIND(R.string.shortcut_find),
    SAVE(R.string.shortcut_save),
    HOME(R.string.shortcut_home),
    END(R.string.shortcut_end),
    PAGE_UP(R.string.shortcut_page_up),
    PAGE_DOWN(R.string.shortcut_page_down),
    TOP(R.string.shortcut_top),
    BOTTOM(R.string.shortcut_bottom),
    GO_HOME(R.string.shortcut_go_home),
    SWITCH_APP(R.string.shortcut_switch_app),
    ESCAPE(R.string.shortcut_escape),
    TAB(R.string.shortcut_tab),
    INTERRUPT(R.string.shortcut_interrupt);

    fun report(os: RemoteOsType): ByteArray {
        val mac = os.usesCommandKey
        val primary = if (mac) KeyboardKey.KEY_META_LEFT.byte else KeyboardKey.KEY_CTRL_LEFT.byte
        val shift = KeyboardKey.KEY_SHIFT_LEFT.byte
        val none: Byte = 0

        fun r(modifier: Byte, key: KeyboardKey) = byteArrayOf(modifier, key.byte)
        fun withPrimary(key: KeyboardKey) = r(primary, key)

        return when (this) {
            COPY -> withPrimary(KeyboardKey.ROW_4_KEY_03)
            CUT -> withPrimary(KeyboardKey.ROW_4_KEY_02)
            PASTE -> withPrimary(KeyboardKey.ROW_4_KEY_04)
            SELECT_ALL -> withPrimary(KeyboardKey.ROW_3_KEY_00)
            UNDO -> withPrimary(KeyboardKey.ROW_4_KEY_01)
            REDO -> if (mac) r((primary.toInt() or shift.toInt()).toByte(), KeyboardKey.ROW_4_KEY_01)
                    else withPrimary(KeyboardKey.ROW_2_KEY_05)
            FIND -> withPrimary(KeyboardKey.ROW_3_KEY_03)
            SAVE -> withPrimary(KeyboardKey.ROW_3_KEY_01)
            // macOS and iPadOS have no Home/End in text: Cmd+Left/Right moves to the line start/end.
            HOME -> if (mac) r(primary, KeyboardKey.KEY_LEFT_ARROW) else r(none, KeyboardKey.KEY_HOME)
            END -> if (mac) r(primary, KeyboardKey.KEY_RIGHT_ARROW) else r(none, KeyboardKey.KEY_END)
            PAGE_UP -> r(none, KeyboardKey.KEY_PAGE_UP)
            PAGE_DOWN -> r(none, KeyboardKey.KEY_PAGE_DOWN)
            TOP -> if (mac) r(primary, KeyboardKey.KEY_UP_ARROW) else r(primary, KeyboardKey.KEY_HOME)
            BOTTOM -> if (mac) r(primary, KeyboardKey.KEY_DOWN_ARROW) else r(primary, KeyboardKey.KEY_END)
            // Cmd+H on macOS and iPadOS; Win+D (show the desktop) elsewhere.
            GO_HOME -> if (mac) withPrimary(KeyboardKey.ROW_3_KEY_05)
                       else r(KeyboardKey.KEY_META_LEFT.byte, KeyboardKey.ROW_3_KEY_02)
            SWITCH_APP -> r(if (mac) primary else KeyboardKey.KEY_ALT.byte, KeyboardKey.KEY_TAB)
            ESCAPE -> r(none, KeyboardKey.KEY_ESCAPE)
            TAB -> r(none, KeyboardKey.KEY_TAB)
            // Real Ctrl+C on every OS, macOS and iPadOS included: it stops the running program in a terminal.
            INTERRUPT -> r(KeyboardKey.KEY_CTRL_LEFT.byte, KeyboardKey.ROW_4_KEY_03)
        }
    }
}
