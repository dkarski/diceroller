package dev.dkarski.diceroller.data

import kotlin.random.Random

/** Production dice: always a uniform random value. The debug build replaces this file (src/debug). */
internal fun defaultDiceRandom() = DiceRandom { sides -> Random.Default.nextInt(1, sides + 1) }
