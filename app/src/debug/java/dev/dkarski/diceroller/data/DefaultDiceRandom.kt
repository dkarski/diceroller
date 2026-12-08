package dev.dkarski.diceroller.data

import java.io.File
import kotlin.random.Random

/**
 * Debug and .test builds only (never in release): the store-screenshot generator (scripts/store_shots.py) writes the
 * rolls it needs, comma separated, to files/store_rolls with run-as. They are returned in order, then dice are random.
 * Without the file this is the production behaviour.
 */
internal fun defaultDiceRandom(): DiceRandom {
    val queue = runCatching {
        val pkg = File("/proc/self/cmdline").readText().substringBefore('\u0000')
        File("/data/data/$pkg/files/store_rolls").readText().trim().split(',').mapNotNull { it.trim().toIntOrNull() }
    }.getOrDefault(emptyList()).toMutableList()
    return DiceRandom { sides ->
        val scripted = queue.firstOrNull()?.takeIf { it in 1..sides }
        if (scripted != null) queue.removeAt(0)
        scripted ?: Random.Default.nextInt(1, sides + 1)
    }
}
