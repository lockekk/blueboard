package io.github.lockekk.blueboard.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.lockekk.blueboard.common.utils.KEYBOARD_HISTORY_MAX_ITEMS

/**
 * What the keyboard sheet shows: the input box text, the text being streamed out, the text typed
 * in direct mode and the history. It lives in the ViewModel, so closing the sheet keeps it.
 */
class KeyboardInputState {

    enum class Kind { BATCH, DIRECT }

    data class HistoryItem(val id: Long, val text: String, val kind: Kind)

    /** The input box text in batch mode. It is also shown in the history as a draft. */
    var draft by mutableStateOf("")

    /** The text being streamed out right now, or null. */
    var sendingText by mutableStateOf<String?>(null)
        private set

    /** How many characters of [sendingText] are already out. */
    var sentCount by mutableIntStateOf(0)

    /** The text typed in direct mode since the last commit. It is already out. */
    var directText by mutableStateOf("")

    /** Counts direct input events, so the idle timer can restart on each one. */
    var directActivity by mutableIntStateOf(0)
        private set

    /** Whether the arrows and edit shortcuts panel is open. It stays as the user left it. */
    var showKeys by mutableStateOf(false)

    /** Sent items, oldest first. */
    val history = mutableStateListOf<HistoryItem>()

    private var nextId = 0L

    val isSending: Boolean get() = sendingText != null

    fun beginSending(text: String) {
        sentCount = 0
        sendingText = text
    }

    fun finishSending(text: String, success: Boolean, clearInput: Boolean) {
        if (success) {
            addToHistory(text, Kind.BATCH)
            if (clearInput && draft == text) draft = ""
        }
        sendingText = null
        sentCount = 0
    }

    fun onDirectInput(newText: String) {
        directText = newText
        directActivity++
    }

    /** Moves the direct-typed text into the history. */
    fun commitDirect() {
        if (directText.isNotBlank()) addToHistory(directText, Kind.DIRECT)
        directText = ""
    }

    fun removeFromHistory(id: Long) {
        history.removeAll { it.id == id }
    }

    fun clearHistory() {
        history.clear()
        draft = ""
    }

    private fun addToHistory(text: String, kind: Kind) {
        if (text.isBlank()) return
        history.add(HistoryItem(nextId++, text, kind))
        while (history.size > KEYBOARD_HISTORY_MAX_ITEMS) history.removeAt(0)
    }
}
