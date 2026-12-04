package com.example.roulette

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.ViewModelStore
import com.example.ui.theme.RadarQuestTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-420dpi")
class RouletteEngineAndUiTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()
  private val vmStore = ViewModelStore()

  @Before
  fun setupMainDispatcher() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDownMainDispatcher() {
    vmStore.clear()
    Dispatchers.resetMain()
  }

  @Test
  fun `roulette screen switches classic and horizontal views and spins without debug panel`() {
    val manager = RouletteStateManager(random = Random(99L))
    vmStore.put("roulette_ui_test", manager)

    composeTestRule.setContent {
      RadarQuestTheme(themeMode = "dark") {
        RouletteTestScreen(stateManager = manager, animationTier = "low")
      }
    }

    composeTestRule.onNodeWithTag("roulette_classic_wheel").assertIsDisplayed()
    composeTestRule.onNodeWithTag("roulette_debug_panel").assertDoesNotExist()

    // Switch live to Horizontal Tape view
    composeTestRule.onNodeWithTag("roulette_view_horizontal").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("roulette_horizontal_tape").assertIsDisplayed()

    // Perform spin via production spin button
    composeTestRule.onNodeWithTag("roulette_spin_button").performClick()
    composeTestRule.waitForIdle()

    assertEquals(1, manager.uiState.value.totalSpins)
    assertEquals(RouletteDisplayView.HORIZONTAL, manager.uiState.value.activeView)

    // Scroll back up to stats chip and verify spin count
    composeTestRule.onNodeWithTag("roulette_lazy_list").performScrollToNode(hasTestTag("roulette_stat_spins"))
    composeTestRule.onNodeWithTag("roulette_stat_spins").assertTextContains("1")

    // Switch back to Classic without losing spin count
    composeTestRule.onNodeWithTag("roulette_view_classic").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("roulette_classic_wheel").assertIsDisplayed()
    assertEquals(1, manager.uiState.value.totalSpins)
  }
}
