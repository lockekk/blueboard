package io.github.lockekk.blueboard.ui.views.keyboard

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import io.github.lockekk.blueboard.common.utils.icons.ControlIcons
import io.github.lockekk.blueboard.ui.components.customButtons.IconSurfaceButton
import io.github.lockekk.blueboard.ui.components.customButtons.SurfaceButton
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.lockekk.blueboard.R
import io.github.lockekk.blueboard.common.utils.AppIcons
import io.github.lockekk.blueboard.common.utils.DIRECT_INPUT_IDLE_TIMEOUT_IN_MILLIS
import io.github.lockekk.blueboard.common.utils.REMOTE_INPUT_NONE
import io.github.lockekk.blueboard.domain.entities.remoteInput.RemoteButtonProperties
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.DirectInputCommitTrigger
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.KeyboardKey
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.KeyboardShortcut
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.RemoteOsType
import io.github.lockekk.blueboard.domain.entities.remoteInput.keyboard.virtualKeyboard.VirtualKeyboardLayout
import io.github.lockekk.blueboard.presentation.viewmodel.KeyboardInputState
import io.github.lockekk.blueboard.ui.components.customButtons.RemoteIconSurfaceButton
import io.github.lockekk.blueboard.ui.theme.surfaceElevationHigh
import kotlinx.coroutines.delay
import kotlin.math.min

private const val INPUT_MIN_LINES = 3
private const val INPUT_MAX_LINES = 8

@Composable
fun VirtualKeyboardModalBottomSheet(
    state: KeyboardInputState,
    sendKeyboardKeyReport: (ByteArray) -> Unit,
    sendTextReport: (String, Boolean) -> Unit,
    directInputMode: Boolean,
    onDirectInputModeChange: (Boolean) -> Unit,
    onShowKeyboardBottomSheetChanged: (Boolean) -> Unit,
    virtualKeyboardLayout: VirtualKeyboardLayout,
    remoteOsType: RemoteOsType,
    directInputCommitTriggers: Set<DirectInputCommitTrigger>,
    toggleIPadKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    KeyboardModalBottomSheet(
        onShowKeyboardBottomSheetChanged = onShowKeyboardBottomSheetChanged,
        windowInsets = WindowInsets.ime,
        modifier = modifier
    ) {
        val context = LocalContext.current
        val focusRequester = remember { FocusRequester() }
        var showHistory by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }

        // Closing the sheet ends the direct typing.
        DisposableEffect(Unit) {
            onDispose { state.commitDirect() }
        }

        // Idle timeout: every direct input event restarts the wait.
        LaunchedEffect(state.directActivity, directInputMode, directInputCommitTriggers) {
            if (directInputMode
                && DirectInputCommitTrigger.IDLE_TIMEOUT in directInputCommitTriggers
                && state.directText.isNotEmpty()
            ) {
                delay(DIRECT_INPUT_IDLE_TIMEOUT_IN_MILLIS)
                state.commitDirect()
            }
        }

        val tapKey: (ByteArray) -> Unit = {
            sendKeyboardKeyReport(it)
            sendKeyboardKeyReport(REMOTE_INPUT_NONE)
        }

        val endDirectOnEnter = {
            if (DirectInputCommitTrigger.ENTER in directInputCommitTriggers) state.commitDirect()
        }

        // Keeps the direct text in step with a key that was just sent to the remote.
        // Backspace, Space and Enter are mirrored. Any other key (arrows, Home, Tab, Ctrl/Cmd
        // shortcuts, Paste...) moves the remote cursor or changes its text in ways the box cannot
        // follow, so the typed text is committed and the box starts empty again.
        val mirrorDirectKey: (ByteArray) -> Unit = { report ->
            val modifier = report[0]
            val key = report[1]
            when {
                modifier != 0.toByte() -> state.commitDirect()
                key == KeyboardKey.KEY_DELETE.byte ->
                    state.onDirectInput(state.directText.dropLastCodePoint())
                key == KeyboardKey.KEY_SPACE_BAR.byte -> state.onDirectInput(state.directText + " ")
                key == KeyboardKey.KEY_ENTER.byte -> endDirectOnEnter()
                else -> state.commitDirect()
            }
        }

        // Toolbar keys: the press is mirrored in direct mode, the release is only forwarded.
        val toolbarSend: (ByteArray) -> Unit = { report ->
            sendKeyboardKeyReport(report)
            if (directInputMode && !report.contentEquals(REMOTE_INPUT_NONE)) mirrorDirectKey(report)
        }

        val shortcutTap: (ByteArray) -> Unit = { report ->
            tapKey(report)
            if (directInputMode) mirrorDirectKey(report)
        }

        StatelessKeyboardView(
            state = state,
            focusRequester = focusRequester,
            sendKeyboardKeyReport = toolbarSend,
            sendTextReport = { text, shouldSendEnter ->
                // Refuse the whole batch if any character cannot be typed, so no text is
                // silently lost and the draft stays for the user to fix.
                if (text.all { virtualKeyboardLayout.canType(it) }) {
                    sendTextReport(text, shouldSendEnter)
                } else {
                    Toast.makeText(context, R.string.batch_unsupported_characters, Toast.LENGTH_LONG).show()
                }
            },
            directInputMode = directInputMode,
            onDirectInputModeChange = {
                if (!it) state.commitDirect()
                onDirectInputModeChange(it)
            },
            showHistory = showHistory,
            onShowHistoryChange = { showHistory = it },
            onDirectTextChange = { newText ->
                // The remote cursor is always at the end, so send the diff against what is already out.
                val old = state.directText
                var common = min(old.length, newText.length).let { max ->
                    var i = 0
                    while (i < max && old[i] == newText[i]) i++
                    i
                }
                // Do not split a surrogate pair (emoji): the remote deletes it with one Backspace.
                if (common > 0 && old[common - 1].isHighSurrogate()) common--
                repeat(old.codePointCount(common, old.length)) {
                    tapKey(RemoteButtonProperties.KeyboardBackspaceButton.input)
                }
                // Only keep what the layout can type, so the box never shows text the remote lacks.
                val typed = StringBuilder(newText.substring(0, common))
                var skipped = false
                for (i in common until newText.length) {
                    val report = virtualKeyboardLayout.getKeyboardKey(newText[i])
                    if (report.contentEquals(REMOTE_INPUT_NONE)) {
                        skipped = true
                        continue
                    }
                    tapKey(report)
                    typed.append(newText[i])
                }
                state.onDirectInput(typed.toString())
                if (skipped) {
                    Toast.makeText(context, R.string.direct_input_unsupported_characters, Toast.LENGTH_SHORT).show()
                }
            },
            onDirectEnter = {
                tapKey(RemoteButtonProperties.KeyboardEnterButton.input)
                endDirectOnEnter()
            },
            onDirectKeySent = mirrorDirectKey,
            onDirectFocusLost = {
                if (DirectInputCommitTrigger.FOCUS_LOST in directInputCommitTriggers) state.commitDirect()
            },
            tapKey = tapKey,
            shortcutTap = shortcutTap,
            remoteOsType = remoteOsType,
            toggleIPadKeyboard = toggleIPadKeyboard,
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.padding_medium))
                .padding(bottom = dimensionResource(id = R.dimen.padding_max))
        )
    }
}

/** Drops the last code point, so an emoji counts as one character like one Backspace does. */
private fun String.dropLastCodePoint(): String =
    if (isEmpty()) this else substring(0, offsetByCodePoints(length, -1))

/** Greys out the first [count] characters: they are already sent. */
private class SentTextTransformation(
    private val count: Int,
    private val style: SpanStyle
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val styled = buildAnnotatedString {
            append(text)
            val end = min(count, text.length)
            if (end > 0) addStyle(style, 0, end)
        }
        return TransformedText(styled, OffsetMapping.Identity)
    }
}

@Composable
private fun StatelessKeyboardView(
    state: KeyboardInputState,
    focusRequester: FocusRequester,
    sendKeyboardKeyReport: (ByteArray) -> Unit,
    sendTextReport: (String, Boolean) -> Unit,
    directInputMode: Boolean,
    onDirectInputModeChange: (Boolean) -> Unit,
    showHistory: Boolean,
    onShowHistoryChange: (Boolean) -> Unit,
    onDirectTextChange: (String) -> Unit,
    onDirectEnter: () -> Unit,
    onDirectKeySent: (ByteArray) -> Unit,
    onDirectFocusLost: () -> Unit,
    tapKey: (ByteArray) -> Unit,
    shortcutTap: (ByteArray) -> Unit,
    remoteOsType: RemoteOsType,
    toggleIPadKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    // In direct mode everything in the box is already out; in batch mode only the streamed part is.
    val sentCount = when {
        directInputMode -> Int.MAX_VALUE
        state.isSending -> state.sentCount
        else -> 0
    }
    val sentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    val transformation = remember(sentCount, sentColor) {
        SentTextTransformation(sentCount, SpanStyle(color = sentColor))
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        if (showHistory) {
            KeyboardHistoryPanel(
                state = state,
                onPick = {
                    // Copy it back to the input box (batch mode), so leave direct mode first.
                    if (directInputMode) onDirectInputModeChange(false)
                    state.draft = it
                    onShowHistoryChange(false)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = if (directInputMode) state.directText else state.draft,
            // While streaming, ignore edits instead of using readOnly: readOnly would hide the keyboard.
            onValueChange = when {
                directInputMode -> onDirectTextChange
                state.isSending -> { _ -> }
                else -> { { state.draft = it } }
            },
            minLines = INPUT_MIN_LINES,
            maxLines = INPUT_MAX_LINES,
            visualTransformation = transformation,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { if (!it.isFocused && directInputMode) onDirectFocusLost() }
                .onPreviewKeyEvent { keyEvent ->
                    if (directInputMode && keyEvent.type == KeyEventType.KeyDown) {
                        val mappedKey = AndroidKeyMapper.getKeyboardReport(keyEvent)
                        if (mappedKey != null) {
                            tapKey(mappedKey)
                            // Mirror the key in the box, so it shows what was sent.
                            val plain = !keyEvent.isCtrlPressed && !keyEvent.isAltPressed && !keyEvent.isMetaPressed
                            if (plain && keyEvent.utf16CodePoint >= 32) {
                                state.onDirectInput(state.directText + keyEvent.utf16CodePoint.toChar())
                            } else {
                                onDirectKeySent(mappedKey)
                            }
                            true
                        } else false
                    } else false
                },
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (directInputMode) {
                        onDirectEnter()
                    } else if (!state.isSending) {
                        sendTextReport(state.draft, true)
                    }
                }
            )
        )

        ToolsRow(
            expanded = state.showKeys,
            onExpandedChange = { state.showKeys = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            // Show or hide the iPad's own on-screen keyboard without closing this sheet
            IconButton(onClick = toggleIPadKeyboard) {
                Icon(
                    imageVector = ControlIcons.Tablet,
                    contentDescription = stringResource(id = R.string.toggle_ipad_keyboard)
                )
            }

            IconButton(
                onClick = { onDirectInputModeChange(!directInputMode) }
            ) {
                Icon(
                    imageVector = ControlIcons.DirectInput,
                    contentDescription = stringResource(id = R.string.direct_input),
                    tint = if (directInputMode) MaterialTheme.colorScheme.primary else LocalContentColor.current
                )
            }

            IconButton(
                onClick = {
                    if (!directInputMode && !state.isSending) {
                        sendTextReport(state.draft, false)
                    }
                },
                enabled = !directInputMode && !state.isSending && state.draft.isNotEmpty(),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = ControlIcons.Send,
                    contentDescription = stringResource(id = R.string.send)
                )
            }

            IconButton(onClick = { onShowHistoryChange(!showHistory) }) {
                Icon(
                    imageVector = ControlIcons.History,
                    contentDescription = stringResource(id = R.string.keyboard_history),
                    tint = if (showHistory) MaterialTheme.colorScheme.primary else LocalContentColor.current
                )
            }
        }

        AnimatedVisibility(
            visible = state.showKeys,
            enter = expandVertically(tween(150)) + fadeIn(tween(150)),
            exit = shrinkVertically(tween(120)) + fadeOut(tween(120))
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                MoreKeysPanel(
                    remoteOsType = remoteOsType,
                    sendKeyboardKeyReport = sendKeyboardKeyReport,
                    shortcutTap = shortcutTap,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** The always-visible row: the input actions and the arrow that opens the key panel. */
@Composable
private fun ToolsRow(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    inputActions: @Composable () -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        inputActions()

        Spacer(modifier = Modifier.weight(1f))

        IconButton(onClick = { onExpandedChange(!expanded) }) {
            Icon(
                imageVector = ControlIcons.ChevronDown,
                contentDescription = stringResource(R.string.keyboard_more_keys),
                modifier = Modifier.rotate(if (expanded) 180f else 0f)
            )
        }
    }
}

private class PanelKey(val shortcut: KeyboardShortcut, val icon: ImageVector)

private val panelShortcuts = listOf(
    PanelKey(KeyboardShortcut.COPY, ControlIcons.Copy),
    PanelKey(KeyboardShortcut.CUT, ControlIcons.Cut),
    PanelKey(KeyboardShortcut.PASTE, ControlIcons.Paste),
    PanelKey(KeyboardShortcut.SELECT_ALL, ControlIcons.SelectAll),
    PanelKey(KeyboardShortcut.UNDO, ControlIcons.Undo),
    PanelKey(KeyboardShortcut.REDO, ControlIcons.Redo),
    PanelKey(KeyboardShortcut.HOME, ControlIcons.LineStart),
    PanelKey(KeyboardShortcut.END, ControlIcons.LineEnd)
)

private class PanelArrow(val properties: RemoteButtonProperties, val icon: ImageVector)

private val panelArrows = listOf(
    PanelArrow(RemoteButtonProperties.KeyboardLeftButton, ControlIcons.ArrowLeft),
    PanelArrow(RemoteButtonProperties.KeyboardUpButton, ControlIcons.ArrowUp),
    PanelArrow(RemoteButtonProperties.KeyboardDownButton, ControlIcons.ArrowDown),
    PanelArrow(RemoteButtonProperties.KeyboardRightButton, ControlIcons.ArrowRight)
)

/** Arrows, then the edit shortcuts and Ctrl+C, all keys of one size. Edit shortcuts use the keys of the remote OS. */
@Composable
private fun MoreKeysPanel(
    remoteOsType: RemoteOsType,
    sendKeyboardKeyReport: (ByteArray) -> Unit,
    shortcutTap: (ByteArray) -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = dimensionResource(id = R.dimen.padding_medium)
    val shape = RoundedCornerShape(14.dp)
    val outline = MaterialTheme.colorScheme.outlineVariant
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            panelArrows.forEach { arrow ->
                // Press and release are sent separately, so holding an arrow repeats it on the host.
                IconSurfaceButton(
                    image = arrow.icon,
                    contentDescription = stringResource(id = arrow.properties.stringRes),
                    touchDown = { sendKeyboardKeyReport(arrow.properties.input) },
                    touchUp = { sendKeyboardKeyReport(REMOTE_INPUT_NONE) },
                    modifier = Modifier.weight(1f).height(48.dp).border(1.dp, outline, shape),
                    shape = shape,
                    iconFillFraction = 0.5f
                )
            }
        }

        panelShortcuts.chunked(4).forEach { rowKeys ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                rowKeys.forEach { key ->
                    IconSurfaceButton(
                        image = key.icon,
                        contentDescription = stringResource(id = key.shortcut.label),
                        touchDown = { shortcutTap(key.shortcut.report(remoteOsType)) },
                        touchUp = {},
                        modifier = Modifier.weight(1f).height(48.dp).border(1.dp, outline, shape),
                        shape = shape,
                        iconFillFraction = 0.5f
                    )
                }
            }
        }

        // Ctrl+C on every OS, so it stops a program in a terminal. Same size as the keys above.
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            val interruptLabel = stringResource(id = KeyboardShortcut.INTERRUPT.label)
            SurfaceButton(
                touchDown = { shortcutTap(KeyboardShortcut.INTERRUPT.report(remoteOsType)) },
                touchUp = {},
                modifier = Modifier.weight(1f).height(48.dp).border(1.dp, outline, shape),
                shape = shape
            ) {
                Text(
                    text = stringResource(id = R.string.control_ctrl_c),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    modifier = Modifier.clearAndSetSemantics { contentDescription = interruptLabel }
                )
            }
            repeat(3) { Spacer(modifier = Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun KeyboardHistoryPanel(
    state: KeyboardInputState,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val draft = state.draft
    val items = state.history

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.keyboard_history),
                style = MaterialTheme.typography.titleSmall
            )
            if (draft.isNotEmpty() || items.isNotEmpty()) {
                TextButton(onClick = { state.clearHistory() }) {
                    Icon(
                        imageVector = AppIcons.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.keyboard_history_clear_all),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }

        if (draft.isNotEmpty() || items.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.heightIn(max = 200.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // The input box content is always here, in its own colour, even when not sent.
                if (draft.isNotEmpty()) {
                    item(key = "draft") {
                        HistoryRow(
                            label = stringResource(id = R.string.keyboard_history_draft),
                            text = draft,
                            icon = AppIcons.Edit,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            onClick = { onPick(draft) },
                            onRemove = { state.draft = "" }
                        )
                    }
                }
                items(items.asReversed(), key = { it.id }) { item ->
                    val direct = item.kind == KeyboardInputState.Kind.DIRECT
                    HistoryRow(
                        label = stringResource(
                            id = if (direct) R.string.keyboard_history_direct else R.string.keyboard_history_sent
                        ),
                        text = item.text,
                        icon = if (direct) AppIcons.Input else AppIcons.Send,
                        containerColor = if (direct) MaterialTheme.colorScheme.surfaceVariant
                                         else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (direct) MaterialTheme.colorScheme.onSurfaceVariant
                                       else MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = { onPick(item.text) },
                        onRemove = { state.removeFromHistory(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    label: String,
    text: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.labelSmall)
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = AppIcons.Close,
                    contentDescription = stringResource(id = R.string.keyboard_history_remove),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
