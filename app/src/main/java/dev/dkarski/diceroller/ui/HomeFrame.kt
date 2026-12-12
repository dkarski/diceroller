package dev.dkarski.diceroller.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.mudita.mmd.components.nav_bar.NavigationBarDefaultsMMD
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD
import dev.dkarski.diceroller.R
import dev.dkarski.diceroller.data.DieKind
import dev.dkarski.diceroller.ui.components.AppButton
import dev.dkarski.diceroller.ui.components.AppOutlinedButton

/** Name of a die kind in headers and menus: D-dice keep their name, Custom and Coin are translated. */
@Composable
fun DieKind.label(): String = when (this) {
    DieKind.Custom -> stringResource(R.string.custom_label)
    DieKind.Coin -> stringResource(R.string.coin_label)
    else -> name
}

/**
 * Shared frame of the dice screens (doc-1 pkt 3): header with the view selector and Settings, a work area and a
 * fixed bottom bar. The selector covers the work area only, so the header and bar never move.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFrame(
    title: String,
    activeView: DieKind?,
    selectorOpen: Boolean,
    onSelectorToggle: () -> Unit,
    onSelect: (DieKind?) -> Unit,
    onSettings: () -> Unit,
    bottomBar: @Composable () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val selectView = stringResource(R.string.select_view)
    Column(Modifier.fillMaxSize()) {
        TopAppBarMMD(
            // MMD 1.0.2 passes its 3 dp divider to width(), so it draws 1 px; native Mudita apps show 3 dp.
            showDivider = false,
            title = {
                Row(
                    Modifier.heightIn(min = 48.dp)
                        .semantics { contentDescription = "$title, $selectView" }
                        .clickable(role = Role.Button, interactionSource = null, indication = null, onClick = onSelectorToggle),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextMMD(title, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        painterResource(R.drawable.ic_chevron_right), contentDescription = null,
                        // The icon mirrors in RTL, so the quarter turn flips too: down when closed, up when open, in both directions.
                        modifier = Modifier.size(20.dp).rotate((if (selectorOpen) -90f else 90f) * (if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f)),
                    )
                }
            },
            actions = {
                Box(
                    Modifier.size(48.dp).noRippleClick(stringResource(R.string.settings_title), onSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_settings), contentDescription = null, modifier = Modifier.size(24.dp))
                }
            },
        )
        HorizontalDividerMMD()
        Box(Modifier.fillMaxWidth().weight(1f)) {
            content()
            if (selectorOpen) ViewSelector(activeView, onSelect, onClose = onSelectorToggle)
        }
        if (selectorOpen) CancelBar(onSelectorToggle) else bottomBar()
    }
}

/** While the selector is open the contextual actions are hidden; Cancel closes it and restores the view (point 7). */
@Composable
private fun CancelBar(onCancel: () -> Unit) {
    HorizontalDividerMMD(thickness = NavigationBarDefaultsMMD.topDividerHeight, color = MaterialTheme.colorScheme.onSurface)
    Row(Modifier.fillMaxWidth().height(76.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        AppOutlinedButton(stringResource(R.string.cancel), onCancel)
    }
}
