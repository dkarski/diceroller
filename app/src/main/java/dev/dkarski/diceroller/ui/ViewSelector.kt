package dev.dkarski.diceroller.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.text.TextMMD
import dev.dkarski.diceroller.R
import dev.dkarski.diceroller.data.DieKind

/**
 * "Select view" in the work area (owner's final choice, December 2026): All dice as a wide bar, the eight kinds as icon
 * tiles in three columns. The active view is inverted (black) with a thicker frame. Tapping a tile selects at once; the
 * tiles are framed like buttons, so they do not read as dice to roll.
 */
private val kinds = listOf(DieKind.D4, DieKind.D6, DieKind.D8, DieKind.D10, DieKind.D12, DieKind.D20, DieKind.Custom, DieKind.Coin)

private fun DieKind.icon(): Int? = when (this) {
    DieKind.D4 -> R.drawable.die_d4; DieKind.D6 -> R.drawable.die_d6; DieKind.D8 -> R.drawable.die_d8
    DieKind.D10 -> R.drawable.die_d10; DieKind.D12 -> R.drawable.die_d12; DieKind.D20 -> R.drawable.die_d20
    DieKind.Coin -> R.drawable.die_coin; DieKind.Custom -> null
}

@Composable
internal fun ViewSelector(active: DieKind?, onSelect: (DieKind?) -> Unit, onClose: () -> Unit) {
    // The panel fills the work area: a tap beside the tiles closes it without changing the view.
    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .clickable(interactionSource = null, indication = null, onClick = onClose),
    ) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TextMMD(stringResource(R.string.select_view), style = MaterialTheme.typography.bodyMedium)
            AllDiceBar(active == null, Modifier.fillMaxWidth().height(52.dp)) { onSelect(null) }
            kinds.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { Tile(it, active == it, Modifier.weight(1f).fillMaxHeight(), 40) { onSelect(it) } }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun fill(on: Boolean): Color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.background

@Composable
private fun ink(on: Boolean): Color = if (on) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface

@Composable
private fun Frame(active: Boolean, label: String, modifier: Modifier, onClick: () -> Unit): Modifier =
    modifier.background(fill(active), RoundedCornerShape(10.dp))
        .border(BorderStroke(if (active) 4.dp else 2.dp, MaterialTheme.colorScheme.onSurface), RoundedCornerShape(10.dp))
        .semantics { contentDescription = label; selected = active }
        .clickable(role = Role.Button, interactionSource = null, indication = null, onClick = onClick)

@Composable
private fun Tile(kind: DieKind, active: Boolean, modifier: Modifier, iconSize: Int, onClick: () -> Unit) {
    val label = kind.label()
    Column(Frame(active, label, modifier, onClick), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        val res = kind.icon()
        if (res != null) Icon(painterResource(res), null, Modifier.size(iconSize.dp), tint = ink(active))
        else Box(Modifier.size(iconSize.dp).border(BorderStroke(2.dp, ink(active)), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            TextMMD("1–N", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ink(active))
        }
        TextMMD(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = ink(active), maxLines = 1)
    }
}

@Composable
private fun AllDiceBar(active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val label = stringResource(R.string.all_dice)
    Box(Frame(active, label, modifier, onClick), contentAlignment = Alignment.Center) {
        TextMMD(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = ink(active))
    }
}
