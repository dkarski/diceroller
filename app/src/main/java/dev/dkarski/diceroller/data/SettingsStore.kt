package dev.dkarski.diceroller.data

import android.content.Context

/** App preferences: language, vibration, keep screen on, theme, Coin presentation and the last dice view. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Vibration on app interactions (also off when touch vibration is off in the phone settings). */
    var vibration: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION, true)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATION, value).apply()

    /** BCP 47 tag of the chosen app language (see [AppLanguages]); null = follow the system language. */
    var languageTag: String?
        get() = prefs.getString(KEY_LANGUAGE, null)?.takeIf { AppLanguages.find(it) != null }
        set(value) = prefs.edit().apply { if (value == null) remove(KEY_LANGUAGE) else putString(KEY_LANGUAGE, value) }.apply()

    /** Display preference only. Coin always contributes 1 (Heads) or 2 (Tails). */
    var coinAsNumbers: Boolean
        get() = prefs.getBoolean(KEY_COIN_NUMBERS, false)
        set(value) = prefs.edit().putBoolean(KEY_COIN_NUMBERS, value).apply()

    /** Keeps the display awake while DiceRoller is in front, until 10 minutes pass without a roll. */
    var keepScreenOn: Boolean
        get() = prefs.getBoolean(KEY_KEEP_SCREEN_ON, false)
        set(value) = prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, value).apply()

    /** Black background, white content; still pure black and white for E Ink. */
    var darkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    /** Last dedicated view (a [DieKind] name); null = All dice. Results, Configuring and Total are never kept. */
    var lastView: String?
        get() = prefs.getString(KEY_LAST_VIEW, null)?.takeIf { v -> DieKind.entries.any { it.name == v } }
        set(value) = prefs.edit().apply { if (value == null) remove(KEY_LAST_VIEW) else putString(KEY_LAST_VIEW, value) }.apply()

    /** Number of dice in the last dedicated view. */
    var lastDiceCount: Int
        get() = prefs.getInt(KEY_LAST_COUNT, 1).coerceIn(1, MAX_DICE)
        set(value) = prefs.edit().putInt(KEY_LAST_COUNT, value.coerceIn(1, MAX_DICE)).apply()

    private companion object {
        const val KEY_LAST_VIEW = "last_view"
        const val KEY_LAST_COUNT = "last_dice_count"

        const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        const val KEY_DARK_THEME = "dark_theme"
        const val KEY_COIN_NUMBERS = "coin_as_numbers"
        const val KEY_LANGUAGE = "language"
        const val KEY_VIBRATION = "vibration"
    }
}
