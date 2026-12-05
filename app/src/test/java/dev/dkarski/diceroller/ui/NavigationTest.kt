package dev.dkarski.diceroller.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NavigationTest {
    @Test fun `home leaves the app, and settings and the custom die return home`() {
        assertNull(Screen.Home.parent())
        listOf(Screen.Settings, Screen.CustomDie).forEach { assertEquals(Screen.Home, it.parent()) }
    }

    @Test fun `settings screens return to settings`() {
        listOf(Screen.Language, Screen.About, Screen.TipJar).forEach { assertEquals(Screen.Settings, it.parent()) }
    }

    @Test fun `about pages return to about`() {
        listOf(Screen.AboutPrivacy, Screen.AboutTerms, Screen.AboutLicenses).forEach { assertEquals(Screen.About, it.parent()) }
    }

    @Test fun `every screen reaches home`() {
        Screen.entries.forEach { start ->
            var screen = start
            repeat(Screen.entries.size) { screen.parent()?.let { screen = it } }
            assertEquals(Screen.Home, screen)
        }
    }
}
