package com.gouying.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gouying.app.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 五入口底部导航的仪器测试（tasks 1.4 / 1.7）。 */
@RunWith(AndroidJUnit4::class)
class NavigationSmokeTest {

    @get:Rule(order = 0)
    val seedDeviceSetupComplete: SeedCompletedDeviceSetupRule = SeedCompletedDeviceSetupRule()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomBarSwitchesAcrossAllFiveDestinations() {
        composeRule.onNodeWithTag("screen_home").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_learn").performClick()
        composeRule.onNodeWithTag("screen_learn").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_ai_camera").performClick()
        composeRule.onNodeWithTag("screen_ai_camera").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_practice").performClick()
        composeRule.onNodeWithTag("screen_practice").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_profile").performClick()
        composeRule.onNodeWithTag("screen_profile").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_home").performClick()
        composeRule.onNodeWithTag("screen_home").assertIsDisplayed()
    }

    @Test
    fun backFromAnotherTabReturnsToHome() {
        composeRule.onNodeWithTag("tab_practice").performClick()
        composeRule.onNodeWithTag("screen_practice").assertIsDisplayed()

        Espresso.pressBack()

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("screen_home").assertIsDisplayed()
    }
}
