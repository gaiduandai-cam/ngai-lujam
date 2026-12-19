package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SeedHymns
import com.example.data.model.HymnCategory
import com.example.ui.navigation.LujamRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context and verify full lujam catalog`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Ngai Lujam", appName)

        val catalog = SeedHymns.loadCatalog(context)
        assertEquals(248, catalog.size)
        assertEquals(248, catalog.count { it.belongsToCategory(HymnCategory.KHRISTIAN_LUZAAM) })
        assertEquals(13, catalog.count { it.belongsToCategory(HymnCategory.NTAMMEI_LU_LANGV) })
        assertEquals(11, catalog.count { it.belongsToCategory(HymnCategory.LUGUANGC_LANGV) })
        assertEquals(15, catalog.count { it.belongsToCategory(HymnCategory.JESU_PUANHMEI_LU) })

        val song1 = catalog.first { it.number == 1 }
        assertTrue(song1.versesText.contains("1. Lum mak lang mei ning tou lana."))
        assertTrue(song1.chorusText.contains("He guanga thuano khang loumei puta."))
    }

    @Test
    fun `home layout shows centered title header search song 1 and sequential footer`() {
        repeat(15) {
            ShadowLooper.idleMainLooper(150, TimeUnit.MILLISECONDS)
            composeTestRule.mainClock.advanceTimeBy(150)
        }
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithTag("current_song_number_badge")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Centered app title & 4 header navigation buttons
        composeTestRule.onNodeWithTag("top_bar_app_title")
            .assertIsDisplayed()
            .assertTextContains("Khristian Ngai Lujam")
        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_HYMNS}")
            .assertIsDisplayed()
            .assertTextContains("Home")
        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_INDEX}")
            .assertIsDisplayed()
            .assertTextContains("Index")
        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_FAVORITES}")
            .assertIsDisplayed()
            .assertTextContains("Save")
        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_SUPPORT}")
            .assertIsDisplayed()
            .assertTextContains("Donate")

        // Search input + Search button + Song #1 displayed by default
        composeTestRule.onNodeWithTag("hymn_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("search_action_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("current_song_number_badge")
            .assertIsDisplayed()
            .assertTextContains("Lu No. 1")

        // Footer sequence buttons: First, Back, Next, Last
        composeTestRule.onNodeWithTag("reader_first_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reader_prev_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reader_next_button")
            .assertIsDisplayed()
            .assertTextContains("#2", substring = true)
        composeTestRule.onNodeWithTag("reader_last_button")
            .assertIsDisplayed()
            .assertTextContains("#255", substring = true)

        // Search song #12 and verify Back -> #11, Next -> #13
        composeTestRule.onNodeWithTag("hymn_search_input").performTextInput("12")
        composeTestRule.onNodeWithTag("search_action_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("current_song_number_badge")
            .assertTextContains("Lu No. 12")
        composeTestRule.onNodeWithTag("reader_prev_button").assertTextContains("#11", substring = true)
        composeTestRule.onNodeWithTag("reader_next_button").assertTextContains("#13", substring = true)

        composeTestRule.onNodeWithTag("reader_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("current_song_number_badge")
            .assertTextContains("Lu No. 13")
        composeTestRule.onNodeWithTag("reader_prev_button").assertTextContains("#12", substring = true)

        composeTestRule.onNodeWithTag("reader_prev_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("current_song_number_badge")
            .assertTextContains("Lu No. 12")

        // Jump to Last and back to First
        composeTestRule.onNodeWithTag("reader_last_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("current_song_number_badge")
            .assertTextContains("Lu No. 255")
        composeTestRule.onNodeWithTag("reader_first_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("current_song_number_badge")
            .assertTextContains("Lu No. 1")

        // Search song #2 using Rongmei spelling variant ("Jingmei") and open it
        composeTestRule.onNodeWithTag("hymn_search_input").performTextInput("Jingmei")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("search_results_list")
            .performScrollToNode(hasTestTag("hymn_card_2"))
        composeTestRule.onNodeWithTag("hymn_card_2").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("current_song_number_badge")
            .assertTextContains("Lu No. 2")
        composeTestRule.onNodeWithTag("reader_prev_button").assertTextContains("#1", substring = true)
        composeTestRule.onNodeWithTag("reader_next_button").assertTextContains("#3", substring = true)

        // Navigate across Index, Save, and Donate header tabs
        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_INDEX}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("248 Lujam").assertIsDisplayed()
        composeTestRule.onNodeWithTag("index_category_${HymnCategory.KHRISTIAN_LUZAAM.id}")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_FAVORITES}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Saved Lujam").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_SUPPORT}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("donate_gpay_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_ABOUT}")
            .assertIsDisplayed()
            .assertTextContains("About")
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_description_text")
            .assertIsDisplayed()
            .assertTextContains("Rongmei Khristmas", substring = true)
        composeTestRule.onNodeWithTag("about_developer_badge")
            .assertIsDisplayed()
            .assertTextContains("Rongmei Online", substring = true)
        composeTestRule.onNodeWithText("Psalm 96:1", substring = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_contact_email")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("Rongmeionline@gmail.com")
        composeTestRule.onNodeWithTag("about_email_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `donate banner appears once at bottom after delay and stays dismissed`() {
        repeat(15) {
            ShadowLooper.idleMainLooper(150, TimeUnit.MILLISECONDS)
            composeTestRule.mainClock.advanceTimeBy(150)
        }
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithTag("current_song_number_badge")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Not shown immediately so opening Song #1 is undisturbed
        assertTrue(
            composeTestRule.onAllNodesWithTag("donate_prompt_banner")
                .fetchSemanticsNodes().isEmpty()
        )

        // Advance past gentle delay (12s)
        composeTestRule.mainClock.advanceTimeBy(12_500L)
        ShadowLooper.idleMainLooper(200, TimeUnit.MILLISECONDS)
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithTag("donate_prompt_banner")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithTag("donate_prompt_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("donate_popup_action_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("donate_popup_dismiss_button")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        // Does not pop up again after dismissal or tab changes
        composeTestRule.mainClock.advanceTimeBy(15_000L)
        ShadowLooper.idleMainLooper(200, TimeUnit.MILLISECONDS)
        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_INDEX}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_HYMNS}").performClick()
        composeTestRule.waitForIdle()

        assertTrue(
            composeTestRule.onAllNodesWithTag("donate_prompt_banner")
                .fetchSemanticsNodes().isEmpty()
        )
    }
}
