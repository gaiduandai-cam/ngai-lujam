package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Ngai Lujam", appName)
  }

  @Test
  fun `app launches past splash and opens lujam and support screens`() {
    // Advance Robolectric main looper past the 1100ms splash delay + crossfade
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

    composeTestRule.onNodeWithTag("hero_support_pill").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("donate_gpay_button")
      .performScrollTo()
      .assertIsDisplayed()
    composeTestRule.onNodeWithTag("support_back_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.waitUntil(timeoutMillis = 5000) {
      composeTestRule
        .onAllNodesWithTag("featured_hymn_banner")
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("featured_hymn_banner").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("reader_back_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
  }
}
