package dev.dkarski.diceroller.data

/** Most dice one dedicated view can show: 4 columns x 5 rows stay legible on 480 x 800 (layout comparison, iteration 2). */
const val MAX_DICE = 20

/** How long a press must last to count as a hold (decision 7). One place, to retune after trying it on the device. */
const val HOLD_MILLIS = 500L

/** Bottom bar state of a dedicated view (doc-1 7.7): More dice, - N dice +, N dice - Edit. */
enum class DiceMode { Single, Configuring, Playing }

/**
 * State of one dedicated view: dice of a single kind, each with its result or null before the first roll.
 * Pure Kotlin like [RollSession]: no Android, no preferences. Transitions follow doc-1 7.8; an action that does not
 * apply in the current mode returns the same state, so the UI cannot reach an impossible combination.
 */
data class DedicatedDice(
    val kind: DieKind,
    val customSides: Int = DieKind.Custom.defaultSides,
    val values: List<Int?> = listOf(null),
    val mode: DiceMode = DiceMode.Single,
) {
    val spec: DieSpec get() = DieSpec(kind, if (kind == DieKind.Custom) customSides else kind.defaultSides)
    val count: Int get() = values.size

    init {
        require(count in 1..MAX_DICE)
        require((count == 1) == (mode == DiceMode.Single)) { "one die is Single, several are Configuring or Playing" }
        require(values.all { it == null || it in 1..spec.sides })
    }

    /**
     * More dice: the second die appears without a roll. Configuring is the preparation of a new roll, not an edit of the
     * previous one, so every result is cleared (iteration 2, point 2).
     */
    fun addMore(): DedicatedDice =
        if (mode == DiceMode.Single) copy(values = List(count + 1) { null }, mode = DiceMode.Configuring) else this

    /** Configuring always has unrolled dice, so a new die simply joins them. */
    fun plus(): DedicatedDice =
        if (mode == DiceMode.Configuring && count < MAX_DICE) copy(values = values + null) else this

    /** Down to one die returns to Single at once, still unrolled. */
    fun minus(): DedicatedDice {
        if (mode != DiceMode.Configuring) return this
        val rest = values.dropLast(1)
        return copy(values = rest, mode = if (rest.size == 1) DiceMode.Single else DiceMode.Configuring)
    }

    /** Rolls every die at once; with several dice this collapses the configuration into Playing (AC18, AC19). */
    fun roll(random: DiceRandom = DiceRandom.Default): DedicatedDice =
        copy(
            values = values.map { random.next(spec.sides) },
            mode = if (count == 1) DiceMode.Single else DiceMode.Playing,
        )

    /** N dice - Edit: back to +/- with the same number of dice, all unrolled again (a new roll is being prepared). */
    fun edit(): DedicatedDice =
        if (mode == DiceMode.Playing) copy(values = values.map { null }, mode = DiceMode.Configuring) else this

    /** The same dice with a new Custom range; editing the range never rolls, so results are cleared. */
    fun withCustomSides(sides: Int): DedicatedDice =
        if (kind != DieKind.Custom || sides == customSides) this
        else copy(customSides = sides, values = values.map { null })

    /** Resumes a remembered view: [count] dice, no results, never Configuring (decision 8). */
    fun withCount(count: Int): DedicatedDice {
        val n = count.coerceIn(1, MAX_DICE)
        return copy(values = List(n) { null }, mode = if (n == 1) DiceMode.Single else DiceMode.Playing)
    }

    /**
     * Hold to see total needs two or more rolled dice. Coins take part like any die: their stored values 1 (heads) and
     * 2 (tails) are summed, exactly as Combine rolls already does, whatever the heads/tails or 1/2 display setting.
     */
    val canShowTotal: Boolean
        get() = count >= 2 && values.all { it != null }

    /** Sum of the current results, or null when [canShowTotal] is false (AC27). */
    val total: Long? get() = if (canShowTotal) values.sumOf { it!!.toLong() } else null

    /** "4 + 1 + 5" for the Total panel; empty when there is no total. */
    val totalParts: String get() = if (canShowTotal) values.joinToString(" + ") else ""
}
