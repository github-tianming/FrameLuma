package com.gouying.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gouying.app.device.DeviceIdentity
import com.gouying.app.device.DeviceSetupSource
import com.gouying.app.ui.MainActivity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 首启路径之一：真机（一加 11 PHB110）首次启动 → 命中精编档案 → 提示「已为一加 11 编排课程」→
 * 点「开始学习」进入首页并写入 DataStore（tasks 3.6）。
 */
@RunWith(AndroidJUnit4::class)
class DeviceFirstLaunchTest {

    @get:Rule(order = 0)
    val clearDeviceSetup: ClearDeviceSetupRule = ClearDeviceSetupRule()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun onePlus11FirstLaunchShowsCuratedPromptThenEntersHome() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val container = (context.applicationContext as GouyingApplication).container
        val identity = DeviceIdentity.current()
        val curated = container.deviceProfileCatalog.curatedFor(identity)
        assumeTrue(
            "当前设备不是一加 11（identity=$identity），跳过精编命中用例",
            curated?.id == "oneplus11",
        )

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("screen_device_setup").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("已为一加 11 编排课程").assertIsDisplayed()
        composeRule.onNodeWithText("一加 11 · 精编课程已适配").assertIsDisplayed()
        // 一加 11 不走三问向导
        assertEquals(
            0,
            composeRule.onAllNodesWithTag("device_setup_progress").fetchSemanticsNodes().size,
        )

        composeRule.onNodeWithTag("device_setup_confirm").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("screen_home").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("screen_home").assertIsDisplayed()

        val record = runBlocking { container.deviceSetupStore.read() }
        assertNotNull("确认后应写入 DataStore", record)
        assertEquals("oneplus11", record!!.profileId)
        assertEquals(DeviceSetupSource.AUTO_DETECTED, record.source)
    }
}
