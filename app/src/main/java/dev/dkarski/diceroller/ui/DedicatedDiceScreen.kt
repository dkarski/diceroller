package dev.dkarski.diceroller.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.mudita.mmd.components.nav_bar.NavigationBarDefaultsMMD
import com.mudita.mmd.components.text.TextMMD
import dev.dkarski.diceroller.R
import dev.dkarski.diceroller.data.*
import dev.dkarski.diceroller.ui.components.AppOutlinedButton
import dev.dkarski.diceroller.ui.components.DottedDivider
import dev.dkarski.diceroller.ui.theme.AppTheme

/** Columns, rows and the square cell size of a dice layout. */
internal data class DiceGrid(val columns: Int, val rows: Int, val cell: Dp)

/**
 * Picks the column count (1..[MAX_COLUMNS], or the forced [columns]) that gives the biggest square cell in the work
 * area; another column only wins by more than 10 %, so near-ties keep fewer columns. For 1..8 dice this reproduces the doc-1 table (1; 1+1; 2+1; 2+2; 2+2+1; ...).
 */
internal fun diceGrid(count: Int, width: Dp, height: Dp, columns: Int? = null): DiceGrid =
    (columns?.let { listOf(it) } ?: (1..MAX_COLUMNS).toList())
        .map { c ->
            val cols = minOf(c, count)
            val rows = (count + cols - 1) / cols
            DiceGrid(cols, rows, minOf(width / cols, height / rows))
        }
        .reduce { best, next -> if (next.cell > best.cell * 1.1f) next else best }

internal const val MAX_COLUMNS = 4

/**
 * One dedicated view: tap the work area to roll every die, hold it to see the total (when available). The bottom
 * bar follows the three states of doc-1 7.7. No Roll button, no standing total, no scrolling.
 */
@Composable
fun DedicatedDiceScreen(
    state: DedicatedDice,
    showTotal: Boolean,
    coinAsNumbers: Boolean,
    selectorOpen: Boolean,
    onSelectorToggle: () -> Unit,
    onSelect: (DieKind?) -> Unit,
    onSettings: () -> Unit,
    onRoll: () -> Unit,
    onShowTotal: () -> Unit,
    onHideTotal: () -> Unit,
    onMore: () -> Unit,
    onPlus: () -> Unit,
    onMinus: () -> Unit,
    onEdit: () -> Unit,
    onEditCustom: () -> Unit,
) {
    HomeFrame(
        title = state.kind.label(),
        activeView = state.kind,
        selectorOpen = selectorOpen,
        onSelectorToggle = onSelectorToggle,
        onSelect = onSelect,
        onSettings = onSettings,
        bottomBar = { DiceBar(state, showTotal, onMore, onPlus, onMinus, onEdit, onHideTotal) },
    ) {
        Column(Modifier.fillMaxSize()) {
            if (state.kind == DieKind.Custom) {
                val editCustomLabel = stringResource(R.string.edit_custom, state.customSides)
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .semantics { contentDescription = editCustomLabel }
                        .clickable(role = Role.Button, interactionSource = null, indication = null, onClick = onEditCustom),
                    contentAlignment = Alignment.Center,
                ) {
                    TextMMD(
                        stringResource(R.string.custom_range, state.customSides),
                        style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold,
                    )
                }
            }
            if (showTotal) TotalPanel(state, coinAsNumbers, onHideTotal) else {
                val rollLabel = stringResource(R.string.roll_all_dice, state.kind.label())
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .tapOrHold(
                            label = rollLabel,
                            onHold = if (state.canShowTotal) onShowTotal else null,
                            holdLabel = stringResource(R.string.hold_to_see_total),
                            onTap = onRoll,
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) { DiceArea(state, coinAsNumbers) }
            }
        }
    }
}

/**
 * Total (owner's final choice, December 2026): a quiet "Total" label in the corner, the result as the dominant element,
 * the parts wrapped under a dotted line. A long list wraps rather than being cut; the result shrinks only when it has
 * many digits.
 */
@Composable
private fun ColumnScope.TotalPanel(state: DedicatedDice, coinAsNumbers: Boolean, onBack: () -> Unit) {
    val total = state.total ?: 0L
    val description = stringResource(R.string.total_description, total)
    val digits = total.toString().length
    val numberSize = when { digits <= 4 -> 112; digits <= 6 -> 80; else -> 52 }
    val legend = if (state.kind == DieKind.Coin && !coinAsNumbers)
        stringResource(R.string.coin_total_legend, stringResource(R.string.coin_heads), stringResource(R.string.coin_tails)) else null
    Column(
        Modifier.weight(1f).fillMaxWidth()
            .semantics { contentDescription = "$description, ${state.totalParts}" }
            .clickable(role = Role.Button, interactionSource = null, indication = null, onClick = onBack)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextMMD(stringResource(R.string.total_title), Modifier.align(Alignment.Start), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.weight(1f))
        TextMMD(total.toString(), fontSize = numberSize.sp, lineHeight = (numberSize + 4).sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.weight(1f))
        DottedDivider()
        Spacer(Modifier.height(12.dp))
        TextMMD(state.totalParts, Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (legend != null) TextMMD(legend, Modifier.fillMaxWidth().padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
    }
}

/** Fixed 76 dp like the Combine rolls bar, so the work area never moves. */
@Composable
private fun DiceBar(
    state: DedicatedDice, showTotal: Boolean, onMore: () -> Unit, onPlus: () -> Unit, onMinus: () -> Unit,
    onEdit: () -> Unit, onHideTotal: () -> Unit,
) {
    HorizontalDividerMMD(thickness = NavigationBarDefaultsMMD.topDividerHeight, color = MaterialTheme.colorScheme.onSurface)
    Row(
        Modifier.fillMaxWidth().height(76.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val count = pluralStringResource(R.plurals.dice_count, state.count, state.count)
        // Total is a read-only view: no configuration here, the bar only leads back (iteration 2, point 4).
        if (showTotal) AppOutlinedButton(stringResource(R.string.tap_to_return), onHideTotal) else when (state.mode) {
            DiceMode.Single -> AppOutlinedButton(stringResource(R.string.more_dice), onMore)
            DiceMode.Configuring -> {
                StepButton("−", stringResource(R.string.remove_die), onMinus, enabled = true)
                TextMMD(count, Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                StepButton("+", stringResource(R.string.add_die), onPlus, enabled = state.count < MAX_DICE)
            }
            DiceMode.Playing -> AppOutlinedButton(stringResource(R.string.dice_edit, count), onEdit)
        }
    }
}

@Composable
private fun StepButton(text: String, description: String, onClick: () -> Unit, enabled: Boolean) {
    AppOutlinedButton(text, onClick, Modifier.width(72.dp).semantics { contentDescription = description }, enabled)
}

@Composable
internal fun DiceArea(state: DedicatedDice, coinAsNumbers: Boolean, columns: Int? = null) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // One size for the whole layout; a short last row stays centred.
        val grid = diceGrid(state.count, maxWidth, maxHeight, columns)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            var index = 0
            repeat(grid.rows) {
                val inRow = minOf(grid.columns, state.count - index)
                Row { repeat(inRow) { DieFace(state.kind, state.values[index++], grid.cell, coinAsNumbers) } }
            }
        }
    }
}

/**
 * Placeholder art. Stability rule (iteration 2, point 5): before and after a roll the die is drawn from the same
 * outline, scaled and centred the same way, so the die never moves or resizes; only the facet lines and the number change.
 */
@Composable
fun DieFace(kind: DieKind, value: Int?, size: Dp, coinAsNumbers: Boolean) {
    val color = MaterialTheme.colorScheme.onSurface
    val description = if (value == null) stringResource(R.string.die_not_rolled, kind.label())
    else stringResource(R.string.result_description, kind.label(), faceText(kind, value, coinAsNumbers))
    Box(Modifier.size(size).padding(size * 0.06f).semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) { drawDie(color, kind, value) }
        if (value != null && kind != DieKind.D6) {
            val text = faceText(kind, value, coinAsNumbers)
            val factor = if (kind == DieKind.Coin && !coinAsNumbers) 0.2f else when (text.length) { 1, 2 -> 0.4f; 3 -> 0.3f; else -> 0.22f }
            TextMMD(
                text, fontSize = (size.value * factor).sp, lineHeight = (size.value * factor * 1.1f).sp,
                // A triangle's optical centre is its incenter (about 61 % down), not the middle of its bounds.
                modifier = if (kind == DieKind.D4) Modifier.offset(y = size * D4_TEXT_DROP) else Modifier,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, softWrap = false,
            )
        }
    }
}

@Composable
private fun faceText(kind: DieKind, value: Int, coinAsNumbers: Boolean): String =
    if (kind == DieKind.Coin) CoinPresentation.text(value, coinAsNumbers, stringResource(R.string.coin_heads), stringResource(R.string.coin_tails))
    else value.toString()

/** How far a D4 number sits below the middle of the cell, as a fraction of the cell (incenter of the outline). */
private const val D4_TEXT_DROP = 0.13f

/** Outline, facet lines (only before the roll) and details kept in both states, in the 100 x 100 viewport of the icons. */
private class Shape(val outline: String, val facets: String = "", val always: String = "")

private val shapes = mapOf(
    DieKind.D4 to Shape("M50 8 L91 86 H9 Z", "M50 8 V59 L9 86 M50 59 L91 86"),
    DieKind.D8 to Shape("M50 6 L88 29 V73 L50 94 L12 73 V29 Z", "M50 6 L12 73 H88 Z"),
    DieKind.D10 to Shape("M50 6 L91 43 V57 L50 94 L9 57 V43 Z", "M50 6 L28 47 L50 61 L72 47 Z M9 43 L28 47 M72 47 L91 43 M9 57 L28 47 M72 47 L91 57 M50 61 V94"),
    DieKind.D12 to Shape("M50 5 L77 14 L94 38 V65 L77 87 L50 96 L23 87 L6 65 V38 L23 14 Z", "M50 28 L72 43 L63 68 H37 L28 43 Z M50 5 V28 M94 38 L72 43 M77 87 L63 68 M23 87 L37 68 M6 38 L28 43"),
    DieKind.D20 to Shape("M50 6 L89 28 V73 L50 95 L11 73 V28 Z", "M50 24 L25 71 H75 Z M50 6 V24 M11 28 L50 24 L89 28 M11 28 L25 71 L11 73 M89 28 L75 71 L89 73 M25 71 L50 95 L75 71"),
    DieKind.Coin to Shape("M12 50 A38 38 0 1 0 88 50 A38 38 0 1 0 12 50 Z", always = "M20 50 A30 30 0 1 0 80 50 A30 30 0 1 0 20 50 Z"),
)

private fun DrawScope.drawDie(color: androidx.compose.ui.graphics.Color, kind: DieKind, value: Int?) {
    val s = size.minDimension
    val w = (s * 0.04f).coerceAtMost(4.dp.toPx()) // the stroke is capped, so one large die is not heavy (F4)
    if (kind == DieKind.D6 || kind == DieKind.Custom) {
        // Rounded square, full cell; D6 adds its pips.
        drawRoundRect(color, Offset(w / 2, w / 2), Size(s - w, s - w), CornerRadius(s * 0.14f), style = Stroke(w))
        if (kind == DieKind.D6) {
            val cells = when (value) {
                1 -> listOf(4); 2 -> listOf(0, 8); 3 -> listOf(0, 4, 8); 4 -> listOf(0, 2, 6, 8)
                5 -> listOf(0, 2, 4, 6, 8); 6 -> listOf(0, 2, 3, 5, 6, 8); else -> emptyList()
            }
            cells.forEach { c -> drawCircle(color, s * 0.075f, Offset(s * (0.25f + 0.25f * (c % 3)), s * (0.25f + 0.25f * (c / 3)))) }
        }
        return
    }
    val shape = shapes.getValue(kind)
    val outline = PathParser().parsePathString(shape.outline).toPath()
    val bounds = outline.getBounds()
    // Fit the outline's own bounds, not the 100-unit viewport, so every kind fills and centres the cell alike.
    val scale = (s - w) / maxOf(bounds.width, bounds.height)
    val dx = (size.width - bounds.width * scale) / 2 - bounds.left * scale
    val dy = (size.height - bounds.height * scale) / 2 - bounds.top * scale
    withTransform({ translate(dx, dy); scale(scale, scale, Offset.Zero) }) {
        val stroke = Stroke(w / scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(outline, color, style = stroke)
        if (shape.always.isNotEmpty()) drawPath(PathParser().parsePathString(shape.always).toPath(), color, style = stroke)
        if (value == null && shape.facets.isNotEmpty()) drawPath(PathParser().parsePathString(shape.facets).toPath(), color, style = stroke)
    }
}

@Preview(widthDp = 360, heightDp = 560, showBackground = true)
@Composable
private fun TwoD6Preview() {
    val state = DedicatedDice(DieKind.D6).addMore().roll(DiceRandom { 5 })
    AppTheme {
        DedicatedDiceScreen(
            state = state, showTotal = false, coinAsNumbers = false, selectorOpen = false, onSelectorToggle = {}, onSelect = {},
            onSettings = {}, onRoll = {}, onShowTotal = {}, onHideTotal = {}, onMore = {}, onPlus = {}, onMinus = {}, onEdit = {},
            onEditCustom = {},
        )
    }
}
