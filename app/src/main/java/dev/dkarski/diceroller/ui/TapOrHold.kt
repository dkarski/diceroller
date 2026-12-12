package dev.dkarski.diceroller.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import dev.dkarski.diceroller.data.HOLD_MILLIS
import kotlinx.coroutines.withTimeoutOrNull

/**
 * A short tap runs [onTap]; a press of [HOLD_MILLIS] runs [onHold] once. One gesture never does both, and a hold
 * swallows the tap even without [onHold] (TASK-7 mockup finding F1: a hold must not roll). [holdLabel] names the
 * hold for screen readers. No ripple or other animation (E Ink).
 */
@Composable
fun Modifier.tapOrHold(
    label: String,
    onHold: (() -> Unit)? = null,
    holdLabel: String? = null,
    onTap: () -> Unit,
): Modifier {
    val tap by rememberUpdatedState(onTap)
    val hold by rememberUpdatedState(onHold)
    return this
        .semantics {
            contentDescription = label
            role = Role.Button
            onClick(label) { tap(); true }
            if (onHold != null && holdLabel != null) onLongClick(holdLabel) { hold?.invoke(); true }
        }
        .pointerInput(Unit) {
            var held = false
            detectTapGestures(
                onPress = {
                    held = false
                    val released = withTimeoutOrNull(HOLD_MILLIS) { tryAwaitRelease(); true }
                    if (released == null) { held = true; hold?.invoke() }
                },
                onTap = { if (!held) tap() },
            )
        }
}
