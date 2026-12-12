package dev.dkarski.diceroller.ui

import androidx.compose.runtime.saveable.Saver
import dev.dkarski.diceroller.data.DedicatedDice
import dev.dkarski.diceroller.data.DiceMode
import dev.dkarski.diceroller.data.DieKind

/** Android saved view state for the dedicated view (null = All dice); never written to preferences. */
val DedicatedDiceSaver = Saver<DedicatedDice?, IntArray>(
    save = { state ->
        if (state == null) intArrayOf()
        else intArrayOf(state.kind.ordinal, state.customSides, state.mode.ordinal) + state.values.map { it ?: -1 }
    },
    restore = { saved ->
        if (saved.isEmpty()) null else runCatching {
            DedicatedDice(
                kind = DieKind.entries[saved[0]], customSides = saved[1], mode = DiceMode.entries[saved[2]],
                values = saved.drop(3).map { if (it < 0) null else it },
            )
        }.getOrNull()
    },
)
