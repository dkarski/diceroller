package dev.dkarski.diceroller.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.components.lazy.LazyColumnMMD
import com.mudita.mmd.components.text.TextMMD
import dev.dkarski.diceroller.R
import dev.dkarski.diceroller.ui.components.DottedDivider
import dev.dkarski.diceroller.ui.theme.AppTheme

// Tips are tall (about 110 dp): two per step, so a swipe never jumps over content that was not seen.
private const val SCROLL_STEP = 2

private class Tip(val title: Int, val text: Int, val glyph: String?)

private val gestures = listOf(
    Tip(R.string.how_focus_title, R.string.how_focus_text, "HOLD"),
    Tip(R.string.how_total_title, R.string.how_total_text, "Σ"),
)

private val howItWorks = listOf(
    Tip(R.string.how_tap_title, R.string.how_tap_text, "TAP"),
    Tip(R.string.how_switch_title, R.string.how_switch_text, null),
    Tip(R.string.how_more_title, R.string.how_more_text, "+ −"),
    Tip(R.string.how_combine_title, R.string.how_combine_text, "2+3"),
    Tip(R.string.how_custom_title, R.string.how_custom_text, "1–N"),
    Tip(R.string.how_coin_title, R.string.how_coin_text, "1 2"),
)

/**
 * Short black-and-white guide (doc-1 pkt 12) in two parts: Gestures (the less obvious ones) and How it works. A picture on the left, text on the right; no animation,
 * no first-run onboarding. The pictures are placeholders. MMD's own list draws the scroll indicator, so a reader sees
 * that more follows below.
 */
@Composable
fun HowToUseScreen(contentPadding: PaddingValues = PaddingValues()) {
    LazyColumnMMD(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(bottom = 16.dp),
        scrollStep = SCROLL_STEP,
    ) {
        item { Heading(R.string.how_gestures_heading) }
        itemsIndexed(gestures) { i, tip -> TipRow(tip, last = i == gestures.lastIndex) }
        item { Heading(R.string.how_works_heading) }
        itemsIndexed(howItWorks) { i, tip -> TipRow(tip, last = i == howItWorks.lastIndex) }
    }
}

/**
 * Section label in the app's existing pattern ([SettingsSection]: titleLarge, bold), with no line of its own: the
 * groups are told apart by space and by the label, and dotted lines only separate tips inside a group.
 */
@Composable
private fun Heading(text: Int) {
    TextMMD(
        stringResource(text), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp),
    )
}

@Composable
private fun TipRow(tip: Tip, last: Boolean) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(
            Modifier.size(64.dp).border(BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface), RoundedCornerShape(8.dp))
                .clearAndSetSemantics { },
            contentAlignment = Alignment.Center,
        ) {
            if (tip.glyph != null) TextMMD(tip.glyph, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1)
            else Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(28.dp).rotate(if (LocalLayoutDirection.current == LayoutDirection.Rtl) -90f else 90f))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TextMMD(stringResource(tip.title), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            TextMMD(stringResource(tip.text), style = MaterialTheme.typography.bodyMedium)
        }
    }
    if (!last) DottedDivider()
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true)
@Composable
private fun HowToUsePreview() {
    AppTheme { HowToUseScreen() }
}
