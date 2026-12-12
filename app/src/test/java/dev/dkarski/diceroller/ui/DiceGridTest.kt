package dev.dkarski.diceroller.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiceGridTest {
    private val w = 328.dp
    private val h = 430.dp

    private fun rows(count: Int): List<Int> {
        val g = diceGrid(count, w, h)
        return List(g.rows) { minOf(g.columns, count - it * g.columns) }
    }

    @Test fun `one to eight dice follow the doc-1 table`() {
        assertEquals(listOf(1), rows(1))
        assertEquals(listOf(1, 1), rows(2))
        assertEquals(listOf(2, 1), rows(3))
        assertEquals(listOf(2, 2), rows(4))
        assertEquals(listOf(2, 2, 1), rows(5))
        assertEquals(listOf(2, 2, 2), rows(6))
        assertEquals(listOf(2, 2, 2, 1), rows(7))
        assertEquals(listOf(2, 2, 2, 2), rows(8))
    }

    @Test fun `more dice never get a noticeably bigger cell`() {
        val cells = (1..20).map { diceGrid(it, w, h).cell }
        assertTrue(cells.zipWithNext().all { (a, b) -> b <= a * 1.1f })
    }

    @Test fun `forced columns are honoured`() {
        val g = diceGrid(6, w, h, columns = 3)
        assertEquals(3, g.columns)
        assertEquals(2, g.rows)
    }
}
