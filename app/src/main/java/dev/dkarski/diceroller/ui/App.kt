package dev.dkarski.diceroller.ui

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.delay
import dev.dkarski.diceroller.data.DedicatedDice
import dev.dkarski.diceroller.data.DieKind
import dev.dkarski.diceroller.data.RollSession
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.dkarski.diceroller.AppConfig
import dev.dkarski.diceroller.R
import dev.dkarski.diceroller.data.AppLanguages
import dev.dkarski.diceroller.ui.components.DottedDivider
import dev.dkarski.diceroller.ui.components.SecondaryLayout

/** Keep screen on releases the display after this long without a roll or other action. */
private const val KEEP_AWAKE_MILLIS = 10 * 60 * 1000L

enum class Screen { Home, CustomDie, Settings, Language, HowToUse, About, AboutPrivacy, AboutTerms, AboutLicenses, TipJar }

/** Where Back goes from each screen; null = leave the app. */
internal fun Screen.parent(): Screen? = when (this) {
    Screen.Home -> null
    Screen.CustomDie, Screen.Settings -> Screen.Home
    Screen.Language, Screen.HowToUse, Screen.About -> Screen.Settings
    Screen.TipJar -> Screen.About
    Screen.AboutPrivacy, Screen.AboutTerms, Screen.AboutLicenses -> Screen.About
}

/** Navigation and shared preferences. Add domain state/screens here when starting an app. */
@Composable
fun App(
    languageTag: String?,
    onLanguageChange: (String?) -> Unit,
    keepScreenOn: Boolean,
    onKeepScreenOnChange: (Boolean) -> Unit,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    vibration: Boolean,
    onVibrationChange: (Boolean) -> Unit,
    coinAsNumbers: Boolean,
    onCoinAsNumbersChange: (Boolean) -> Unit,
    initialView: DieKind? = null,
    initialDiceCount: Int = 1,
    onViewChange: (DieKind?, Int) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val view = LocalView.current
    var session by rememberSaveable(stateSaver = RollSessionSaver) { mutableStateOf(RollSession()) }
    // Dedicated view (null = All dice). It is a peer mode of Home, not a deeper screen; the remembered view and count
    // come from preferences, results, Configuring and Total never do.
    var dedicated by rememberSaveable(stateSaver = DedicatedDiceSaver) {
        mutableStateOf(initialView?.let { DedicatedDice(it, session.customSides).withCount(initialDiceCount) })
    }
    var selectorOpen by rememberSaveable { mutableStateOf(false) }
    var showTotal by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(dedicated?.kind, dedicated?.count) { onViewChange(dedicated?.kind, dedicated?.count ?: 1) }
    // Every accepted action counts as activity for Keep screen on.
    var activity by remember { mutableIntStateOf(0) }
    fun feedback() {
        activity++
        if (vibration) view.vibrate(Haptic.Tap)
    }
    // Keep screen on: only while DiceRoller is in front (a window flag, no permission), and released after
    // KEEP_AWAKE_MILLIS without activity so a forgotten open app cannot drain the battery.
    LaunchedEffect(keepScreenOn, activity) {
        view.keepScreenOn = keepScreenOn
        if (keepScreenOn) {
            delay(KEEP_AWAKE_MILLIS)
            view.keepScreenOn = false
        }
    }
    DisposableEffect(view) { onDispose { view.keepScreenOn = false } }
    // This effect belongs to the app, not Home: time spent in Settings does not restart the timeout.
    LaunchedEffect(session.latest) {
        val expected = session.latest ?: return@LaunchedEffect
        val remaining = expected.expiresAtMillis - SystemClock.elapsedRealtime()
        if (remaining > 0) delay(remaining)
        session = session.expire(expected, SystemClock.elapsedRealtime())
    }
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    val screenStates = rememberSaveableStateHolder()
    val back: () -> Unit = { screen.parent()?.let { screen = it } }
    BackHandler(enabled = screen.parent() != null, onBack = back)
    fun openView(kind: DieKind?) {
        selectorOpen = false
        showTotal = false
        session = session.dismissLatest()
        dedicated = kind?.let { DedicatedDice(it, session.customSides) }
        feedback()
    }
    // On Home, system Back ends Combine (same as Done) instead of leaving the app.
    BackHandler(enabled = screen == Screen.Home && session.combining) {
        session = session.setCombining(false); feedback()
    }
    // Back closes the selector, then Total, then leaves the dedicated view for All dice (decision 10).
    BackHandler(enabled = screen == Screen.Home && (selectorOpen || showTotal || dedicated != null)) {
        when {
            selectorOpen -> selectorOpen = false
            showTotal -> showTotal = false
            else -> dedicated = null
        }
    }
    val about = remember(context) {
        AboutInfo(
            context.getString(R.string.app_name),
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty(),
            AppConfig.DEVELOPER_NAME,
        )
    }
    var emailAvailable by remember { mutableStateOf(hasEmailApp(context)) }
    var contactCopied by rememberSaveable { mutableStateOf(false) }
    val contact = if (AppConfig.DEVELOPER_EMAIL.isBlank()) null else ContactState(AppConfig.DEVELOPER_EMAIL, emailAvailable, contactCopied)
    val supportEnabled = isSupportUrl(AppConfig.SUPPORT_URL)
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        screenStates.SaveableStateProvider(screen.name) {
            when (screen) {
                Screen.Home -> dedicated?.let { dice ->
                    DedicatedDiceScreen(
                        state = dice,
                        showTotal = showTotal && dice.canShowTotal,
                        coinAsNumbers = coinAsNumbers,
                        selectorOpen = selectorOpen,
                        onSelectorToggle = { selectorOpen = !selectorOpen },
                        onSelect = ::openView,
                        onSettings = { selectorOpen = false; showTotal = false; screen = Screen.Settings },
                        onRoll = { dedicated = dice.roll(); feedback() },
                        onShowTotal = { showTotal = true; feedback() },
                        onHideTotal = { showTotal = false },
                        onMore = { dedicated = dice.addMore(); feedback() },
                        onPlus = { dedicated = dice.plus(); feedback() },
                        onMinus = { dedicated = dice.minus(); feedback() },
                        onEdit = { dedicated = dice.edit(); feedback() },
                        onEditCustom = { screenStates.removeState(Screen.CustomDie.name); screen = Screen.CustomDie; feedback() },
                    )
                } ?: DiceScreen(
                    selectorOpen = selectorOpen,
                    onSelectorToggle = { selectorOpen = !selectorOpen },
                    onSelect = ::openView,
                    onFocus = { kind -> openView(kind) },
                    session = session,
                    coinAsNumbers = coinAsNumbers,
                    onRoll = { kind -> session = session.roll(kind, SystemClock.elapsedRealtime()); feedback() },
                    onCombiningChange = { enabled -> session = session.setCombining(enabled); feedback() },
                    onEditCustom = {
                        // Forget any earlier, unsaved edit: the editor always opens on the current range, selected.
                        screenStates.removeState(Screen.CustomDie.name)
                        session = session.dismissLatest()
                        screen = Screen.CustomDie
                        feedback()
                    },
                    onReroll = { if (session.canReroll) { session = session.reroll(); feedback() } },
                    // The single result is momentary: it does not wait on the dice screen while Settings is open.
                    onSettings = { selectorOpen = false; session = session.dismissLatest(); screen = Screen.Settings },
                )
                Screen.CustomDie -> CustomDieScreen(
                    sides = session.customSides,
                    onSave = { sides ->
                        session = session.editCustom(sides)
                        dedicated = dedicated?.withCustomSides(sides)
                        screen = Screen.Home; feedback()
                    },
                    onBack = back,
                )
                Screen.Settings -> SecondaryLayout(stringResource(R.string.settings_title), back) { padding ->
                    SettingsScreen(
                        vibration = vibration,
                        onVibrationChange = onVibrationChange,
                        languageName = AppLanguages.find(languageTag)?.nativeName ?: stringResource(R.string.language_system_default),
                        onLanguage = { screen = Screen.Language },
                        onHowToUse = { screen = Screen.HowToUse },
                        onAbout = { contactCopied = false; screen = Screen.About },
                        contentPadding = padding,
                        appSettings = {
                            SettingsSwitchRow(
                                label = stringResource(R.string.keep_screen_on),
                                checked = keepScreenOn,
                                onCheckedChange = { onKeepScreenOnChange(it); feedback() },
                            )
                            DottedDivider()
                            SettingsSwitchRow(
                                label = stringResource(R.string.dark_theme),
                                checked = darkTheme,
                                onCheckedChange = { onDarkThemeChange(it); feedback() },
                            )
                            DottedDivider()
                            SettingsSwitchRow(
                                label = stringResource(R.string.coin_as_numbers),
                                checked = coinAsNumbers,
                                onCheckedChange = { onCoinAsNumbersChange(it); feedback() },
                            )
                        },
                    )
                }
                Screen.Language -> LanguageScreen(languageTag, onSelect = { tag ->
                    screen = Screen.Settings
                    onLanguageChange(tag)
                }, onBack = back)
                Screen.HowToUse -> SecondaryLayout(stringResource(R.string.how_to_use), back) { padding ->
                    HowToUseScreen(padding)
                }
                Screen.About -> SecondaryLayout(stringResource(R.string.about_title), back) { padding ->
                    AboutScreen(
                        about = about,
                        contact = contact,
                        onContact = { if (!openContactEmail(context, AppConfig.CONTACT_SUBJECT)) emailAvailable = false },
                        onCopyEmail = { copyDeveloperEmail(context); contactCopied = true },
                        onPage = { screen = when (it) { AboutPage.Privacy -> Screen.AboutPrivacy; AboutPage.Terms -> Screen.AboutTerms; AboutPage.Licenses -> Screen.AboutLicenses } },
                        onTipJar = if (supportEnabled) { { screen = Screen.TipJar } } else null,
                        contentPadding = padding,
                    )
                }
                Screen.AboutPrivacy, Screen.AboutTerms, Screen.AboutLicenses -> {
                    val page = when (screen) { Screen.AboutPrivacy -> AboutPage.Privacy; Screen.AboutTerms -> AboutPage.Terms; else -> AboutPage.Licenses }
                    AboutPageScreen(page, about, contact, onBack = back)
                }
                Screen.TipJar -> SecondaryLayout(stringResource(R.string.about_tip_jar), back) { padding ->
                    TipJarScreen(AppConfig.SUPPORT_URL, padding)
                }
            }
        }
    }

}
