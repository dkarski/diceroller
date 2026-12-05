package dev.dkarski.diceroller

import androidx.annotation.DrawableRes

/** Per-app identity. Empty contact/support values hide their UI. App name lives in strings.xml. */
object AppConfig {
    const val DEVELOPER_NAME = "Daniel Karski"
    const val DEVELOPER_EMAIL = "daniel.karski5q@gmail.com"
    const val CONTACT_SUBJECT = "Feedback"
    const val SUPPORT_URL = "https://ko-fi.com/danielkarski"
    /** Name of the tip service shown in the Tip jar text ("…a tip on Ko-fi"); empty = the URL's host. */
    const val SUPPORT_NAME = "Ko-fi"

    /**
     * What About shows with the app name: the launcher icon above it, or the app's own illustration below the contact.
     * For an illustration use, for example, `AboutHeader.Illustration(R.drawable.ill_about)`.
     */
    val ABOUT_HEADER: AboutHeader = AboutHeader.Icon
}

/** The two About headers. Choose one per app in [AppConfig.ABOUT_HEADER]. */
sealed interface AboutHeader {
    /** The launcher icon (`ic_launcher_foreground`) above the name: the same mark as on the home screen. */
    data object Icon : AboutHeader

    /**
     * The app's own line illustration between the contact and the rows, instead of the icon. Draw it wide and low
     * (Unfurling: 360 × 100 dp) in black on transparent; it is tinted with the ink colour and is decoration only.
     * It takes only the space the rows leave, so About never scrolls.
     */
    data class Illustration(@DrawableRes val drawable: Int) : AboutHeader
}
