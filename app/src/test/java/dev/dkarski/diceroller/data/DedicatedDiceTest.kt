package dev.dkarski.diceroller.data

import org.junit.Assert.*
import org.junit.Test

class DedicatedDiceTest {
    private fun sequence(vararg values: Int): DiceRandom {
        val iterator = values.iterator()
        return DiceRandom { sides -> iterator.nextInt().also { require(it in 1..sides) } }
    }

    private fun d6() = DedicatedDice(DieKind.D6)

    @Test fun `a new view is a single die without a result`() {
        val state = d6()
        assertEquals(DiceMode.Single, state.mode)
        assertEquals(listOf<Int?>(null), state.values)
    }

    @Test fun `More dice adds a second die without rolling and opens Configuring`() {
        val state = d6().addMore()
        assertEquals(DiceMode.Configuring, state.mode)
        assertEquals(listOf<Int?>(null, null), state.values)
    }

    @Test fun `a single die rolls and stays Single`() {
        val state = d6().roll(sequence(5))
        assertEquals(DiceMode.Single, state.mode)
        assertEquals(listOf<Int?>(5), state.values)
    }

    @Test fun `rolling in Configuring and Playing leads to Playing`() {
        val configuring = d6().addMore()
        val playing = configuring.roll(sequence(2, 3))
        assertEquals(DiceMode.Playing, playing.mode)
        assertEquals(DiceMode.Playing, playing.roll(sequence(6, 1)).mode)
    }

    @Test fun `More dice clears the result of the single die`() {
        val rolled = d6().roll(sequence(4))
        val more = rolled.addMore()
        assertEquals(listOf<Int?>(null, null), more.values)
    }

    @Test fun `plus and minus work on unrolled dice`() {
        val more = d6().addMore().plus()
        assertEquals(listOf<Int?>(null, null, null), more.values)
        assertEquals(2, more.minus().count)
        assertFalse(more.canShowTotal)
    }

    @Test fun `minus from two dice returns to Single at once`() {
        val back = d6().addMore().minus()
        assertEquals(DiceMode.Single, back.mode)
        assertEquals(1, back.count)
    }

    @Test fun `Edit returns from Playing to Configuring with the same count and no results`() {
        val playing = d6().addMore().plus().roll(sequence(2, 5, 1))
        val editing = playing.edit()
        assertEquals(DiceMode.Configuring, editing.mode)
        assertEquals(listOf<Int?>(null, null, null), editing.values)
        assertNull(editing.total)
    }

    @Test fun `a roll after Edit starts a new set`() {
        val again = d6().addMore().roll(sequence(2, 5)).edit().plus().roll(sequence(6, 6, 6))
        assertEquals(DiceMode.Playing, again.mode)
        assertEquals(18L, again.total)
    }

    @Test fun `actions outside their mode change nothing`() {
        val single = d6()
        assertSame(single, single.plus())
        assertSame(single, single.minus())
        assertSame(single, single.edit())
        val playing = d6().addMore().roll(sequence(1, 1))
        assertSame(playing, playing.plus())
        assertSame(playing, playing.minus())
        assertSame(playing, playing.addMore())
    }

    @Test fun `the number of dice is limited`() {
        var state = d6().addMore()
        repeat(MAX_DICE + 10) { state = state.plus() }
        assertEquals(MAX_DICE, state.count)
        assertSame(state, state.plus())
    }

    @Test fun `total needs two or more rolled numeric dice`() {
        assertNull(d6().roll(sequence(3)).total)
        assertNull(d6().addMore().total)
        assertNull(d6().addMore().roll(sequence(4, 1)).edit().total)
        val rolled = DedicatedDice(DieKind.D10).addMore().plus().roll(sequence(4, 1, 5))
        assertEquals(10L, rolled.total)
        assertEquals("4 + 1 + 5", rolled.totalParts)
    }

    @Test fun `coins add up like dice with heads as 1 and tails as 2`() {
        val coins = DedicatedDice(DieKind.Coin).addMore().plus().roll(sequence(1, 2, 2))
        assertTrue(coins.canShowTotal)
        assertEquals(5L, coins.total)
        assertEquals("1 + 2 + 2", coins.totalParts)
        assertNull(DedicatedDice(DieKind.Coin).roll(sequence(2)).total)
    }

    @Test fun `custom dice use their own range and a new range clears results`() {
        val requested = mutableListOf<Int>()
        val random = DiceRandom { sides -> requested += sides; sides }
        val custom = DedicatedDice(DieKind.Custom, customSides = 250).addMore().roll(random)
        assertEquals(listOf(250, 250), requested)
        assertEquals(500L, custom.total)
        val changed = custom.withCustomSides(30)
        assertEquals(listOf<Int?>(null, null), changed.values)
        assertEquals(30, changed.spec.sides)
        assertSame(custom, custom.withCustomSides(250))
    }

    @Test fun `a remembered count resumes as Playing without results and is clamped`() {
        val resumed = d6().withCount(3)
        assertEquals(DiceMode.Playing, resumed.mode)
        assertEquals(listOf<Int?>(null, null, null), resumed.values)
        assertEquals(DiceMode.Single, d6().withCount(1).mode)
        assertEquals(MAX_DICE, d6().withCount(99).count)
        assertEquals(1, d6().withCount(0).count)
    }

    @Test fun `a die outside its range is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { DedicatedDice(DieKind.D6, values = listOf(7)) }
        assertThrows(IllegalArgumentException::class.java) { DedicatedDice(DieKind.D6, values = listOf(null, null)) }
    }
}
