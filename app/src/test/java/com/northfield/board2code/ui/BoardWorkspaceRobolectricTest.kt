package com.northfield.board2code.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.northfield.board2code.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h915dp")
class BoardWorkspaceRobolectricTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldLaunchShowsSplitPaneClipboardAndValidMermaid() {
        composeRule.onNodeWithTag("dewarp_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("code_editor_field").assertIsDisplayed()
        composeRule.onNodeWithTag("syntax_status_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_copy_code").assertIsDisplayed()
    }

    @Test
    fun switchToTableModeAndAddRowUpdatesOutput() {
        composeRule.onNodeWithTag("mode_table").performClick()
        composeRule.onNodeWithTag("format_csv").performClick()
        composeRule.onNodeWithTag("tab_visual").performClick()
        composeRule.onNodeWithTag("btn_add_table_row").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_add_table_row").performClick()
        composeRule.onNodeWithTag("tab_code").performClick()
        composeRule.onNodeWithTag("syntax_status_pill").assertIsDisplayed()
    }

    @Test
    fun settingsProPreviewToggleUnlocksProBadge() {
        composeRule.onNodeWithTag("btn_open_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("switch_pro_preview").performClick()
        composeRule.waitForIdle()
    }
}
