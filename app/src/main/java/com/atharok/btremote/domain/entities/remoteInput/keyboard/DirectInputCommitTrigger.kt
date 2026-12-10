package com.atharok.btremote.domain.entities.remoteInput.keyboard

import androidx.annotation.StringRes
import com.atharok.btremote.R

/** When direct typing counts as finished and the typed text is added to the history. */
enum class DirectInputCommitTrigger(@param:StringRes val label: Int) {
    IDLE_TIMEOUT(R.string.direct_input_commit_idle),
    ENTER(R.string.direct_input_commit_enter),
    FOCUS_LOST(R.string.direct_input_commit_focus)
}
