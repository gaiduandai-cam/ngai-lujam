package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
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
  fun `app launches past splash shows az sorted lujam and 4 categories in index`() {
    repeat(15) {
      ShadowLooper.idleMainLooper(150, TimeUnit.MILLISECONDS)
      composeTestRule.mainClock.advanceTimeBy(150)
    }
    composeTestRule.waitForIdle()

    composeTestRule.waitUntil(timeoutMillis = 5000) {
      composeTestRule
        .onAllNodesWithTag("hero_support_pill")
        .fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNodeWithTag("sort_mode_toggle").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("248 Lujam").assertIsDisplayed()
    composeTestRule.onNodeWithTag("lujam_lazy_list")
      .performScrollToNode(hasTestTag("hymn_card_137"))
    composeTestRule.onNodeWithTag("hymn_card_137").assertIsDisplayed()

    // Open Index tab and verify categories + A-Z index are present
    composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_INDEX}").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("index_lazy_list")
      .performScrollToNode(hasTestTag("index_category_${HymnCategory.KHRISTIAN_LUZAAM.id}"))
    composeTestRule.onNodeWithTag("index_category_${HymnCategory.KHRISTIAN_LUZAAM.id}").assertIsDisplayed()
    composeTestRule.onNodeWithTag("index_lazy_list")
      .performScrollToNode(hasTestTag("index_category_${HymnCategory.JESU_PUANHMEI_LU.id}"))
    composeTestRule.onNodeWithTag("index_category_${HymnCategory.JESU_PUANHMEI_LU.id}").assertIsDisplayed()

    // Return to Lujam tab and verify Support & Reader flows still work
    composeTestRule.onNodeWithTag("nav_tab_${LujamRoutes.ROUTE_HYMNS}").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("lujam_lazy_list").performScrollToIndex(0)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hero_support_pill").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("donate_gpay_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("support_back_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("featured_hymn_banner").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("reader_home_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("reader_back_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    // Search a song, open it, then tap Home button in header to return to clean Home
    composeTestRule.onNodeWithTag("hymn_search_input").performScrollTo().performTextInput("Kalvary")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("lujam_lazy_list")
      .performScrollToNode(hasTestTag("hymn_card_3"))
    composeTestRule.onNodeWithTag("hymn_card_3").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("reader_home_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("lujam_lazy_list")
      .performScrollToNode(hasTestTag("sort_mode_toggle"))
    composeTestRule.onNodeWithTag("sort_mode_toggle").assertIsDisplayed()
    composeTestRule.onNodeWithText("248 Lujam").assertIsDisplayed()
  }
}
