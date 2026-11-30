package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComposeUiRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `bottom navigation switches across all four primary screens`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_calendar").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_birthday").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("birthday_name_input").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_converter").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("converter_year_input").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("پوسته و ظاهر برنامه").assertIsDisplayed()
    }

    @Test
    fun `calendar month navigation and today button work smoothly`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("prev_month_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `historical events explorer opens and filters by query`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("open_explorer_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("explorer_search_input").performTextInput("آپولو")
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("فرود فضاپیمای آپولو ۱۱ بر سطح ماه", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("explorer_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_calendar").assertIsDisplayed()
    }

    @Test
    fun `birthday form saves profile and displays countdown`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_birthday").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("birthday_name_input").performScrollTo().performTextInput("مریم")
        composeRule.onNodeWithTag("save_birthday_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("روز تا تولد بعدی").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("روز تا تولد بعدی").assertIsDisplayed()
        composeRule.onNodeWithText("مریم").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `converter validates invalid date and swaps calendars`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_converter").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("converter_year_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("converter_year_input").performTextInput("1404")
        composeRule.onNodeWithTag("converter_day_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("converter_day_input").performTextInput("32")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("converter_error_text").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("converter_today_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("converter_result_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("swap_calendars_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("converter_result_text").performScrollTo().assertIsDisplayed()
    }
}
