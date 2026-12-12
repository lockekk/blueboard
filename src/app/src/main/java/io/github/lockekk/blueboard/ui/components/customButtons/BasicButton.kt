package io.github.lockekk.blueboard.ui.components.customButtons

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import io.github.lockekk.blueboard.ui.components.DefaultElevatedCard
import io.github.lockekk.blueboard.ui.theme.surfaceElevationMedium
import io.github.lockekk.blueboard.ui.theme.surfaceElevationShadow

@Composable
private fun StatefulCustomButton(
    touchDown: () -> Unit,
    touchUp: () -> Unit,
    content: @Composable (clickModifier: Modifier) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current

    // The collector below runs for as long as the button exists, so it must call
    // the newest callbacks, not the ones from the first composition.
    val currentTouchDown by rememberUpdatedState(touchDown)
    val currentTouchUp by rememberUpdatedState(touchUp)

    // Set the moment a finger touches the button, before its click arrives. The
    // press interaction cannot be used for this: on a quick tap it can reach the
    // collector after the click. Plain storage, so setting it never recomposes.
    val touched = remember { booleanArrayOf(false) }

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    currentTouchDown()
                }
                is PressInteraction.Release -> currentTouchUp()
                is PressInteraction.Cancel -> {
                    touched[0] = false
                    currentTouchUp()
                }
            }
        }
    }

    // A touch already sent its keypress through the press and release above.
    // An accessibility click (TalkBack) has no touch, so send a whole keypress here.
    val onClick: () -> Unit = {
        if (touched[0]) {
            touched[0] = false
        } else {
            currentTouchDown()
            currentTouchUp()
        }
    }

    val clickModifier = Modifier
        .pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                touched[0] = true
            }
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick
        )

    content(clickModifier)
}

@Composable
private fun CustomButton(
    touchDown: () -> Unit,
    touchUp: () -> Unit,
    shape: Shape,
    content: @Composable () -> Unit
) {
    StatefulCustomButton(
        touchDown = touchDown,
        touchUp = touchUp
    ) { clickModifier ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .clipToBounds()
                .then(clickModifier),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

// ---- Surface Button ----

@Composable
fun SurfaceButton(
    touchDown: () -> Unit,
    touchUp: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    elevation: Dp = surfaceElevationMedium(),
    shadowElevation: Dp = surfaceElevationShadow(),
    content: @Composable () -> Unit
) {
    DefaultElevatedCard(
        modifier = modifier,
        shape = shape,
        elevation = elevation,
        shadowElevation = shadowElevation
    ) {
        CustomButton(
            touchDown = touchDown,
            touchUp = touchUp,
            shape = shape,
            content = content
        )
    }
}

// ---- Raw Button ----

@Composable
fun RawButton(
    touchDown: () -> Unit,
    touchUp: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        CustomButton(
            touchDown = touchDown,
            touchUp = touchUp,
            shape = shape,
            content = content
        )
    }
}