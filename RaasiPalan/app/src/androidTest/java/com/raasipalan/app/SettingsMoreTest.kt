package com.raasipalan.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Settings > More: Refer a friend, Explore more apps, Privacy policy.
 * External apps (share sheet, Play Store) are not launched here -- what's checked is the message
 * and links they'd receive, the graceful path for a missing link, and the offline policy viewer.
 */
@RunWith(AndroidJUnit4::class)
class SettingsMoreTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun ctx() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun moreOptions_showAndPrivacyPolicyOpensOfflineAndCloses() {
        val startLang = Store(ctx()).lang
        composeTestRule.onNodeWithText(L.t("settings", startLang)).performClick()
        composeTestRule.onNodeWithText("English").performClick()
        composeTestRule.waitForIdle()

        // All three options are present on the Settings page.
        composeTestRule.onAllNodesWithText(L.t("refer", 0)).assertCountEquals(1)
        composeTestRule.onAllNodesWithText(L.t("moreApps", 0)).assertCountEquals(1)
        composeTestRule.onAllNodesWithText(L.t("privacy", 0)).assertCountEquals(1)

        // Privacy policy opens in-app (bundled asset, no network) ...
        composeTestRule.onNodeWithText(L.t("privacy", 0)).performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(
            "policy title should be shown",
            composeTestRule.onAllNodesWithText("Privacy Policy", substring = true).fetchSemanticsNodes().isNotEmpty()
        )
        composeTestRule.onAllNodesWithText(L.t("policyMissing", 0)).assertCountEquals(0)

        // ... and Back returns to Settings.
        composeTestRule.onNodeWithText("← " + L.t("back", 0)).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText(L.t("refer", 0)).assertCountEquals(1)
    }

    @Test
    fun policyAsset_loadsAndParses() {
        val text = loadPolicy(ctx())
        assertNotNull("privacy_policy.md asset must be bundled", text)
        val blocks = parsePolicy(text!!)
        assertTrue(blocks.first() is PolicyBlock.Title)
        val headings = blocks.filterIsInstance<PolicyBlock.Heading>()
        assertEquals(9, headings.size)
        assertTrue(headings.last().text.contains("Contact"))
        assertTrue(blocks.filterIsInstance<PolicyBlock.Para>().any { it.text.contains("sabbu.ask@gmail.com") })
    }

    @Test
    fun referMessage_hasNameDescriptionAndLink_inEveryLanguage() {
        val link = AppLinks.downloadLink()
        assertNotNull(link)
        assertTrue(link!!.startsWith("https://"))
        for (lang in 0..3) {
            val msg = AppLinks.referMessage(lang)
            assertTrue(msg.contains(L.t("app", lang)))
            assertTrue(msg.contains(L.t("shareBody", lang)))
            assertTrue(msg.contains(link))
        }
        assertTrue(AppLinks.DEVELOPER_PAGE.startsWith("https://play.google.com/store/apps/developer"))
    }

    @Test
    fun blankLink_isHandledWithoutCrashing() {
        var opened = true
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            opened = AppLinks.openUrl(ctx(), "", 0)
        }
        assertFalse(opened)
    }
}
