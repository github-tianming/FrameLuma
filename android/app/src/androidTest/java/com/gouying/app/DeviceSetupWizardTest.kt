package com.gouying.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gouying.app.brand.GouyingTheme
import com.gouying.app.device.DataStoreDeviceSetupStore
import com.gouying.app.device.DeviceIdentity
import com.gouying.app.device.DeviceSetupRecord
import com.gouying.app.device.DeviceSetupSource
import com.gouying.app.device.DeviceSetupStore
import com.gouying.app.device.GenericDeviceAnswers
import com.gouying.app.device.ProbeStatus
import com.gouying.app.device.UnavailableCameraCapabilityProbe
import com.gouying.app.ui.GouyingAppRoot
import com.gouying.app.ui.screens.DeviceProfileScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 首启路径之二：通用机型走三问向导（品牌 / 专业模式 / 2x 镜头）→ 写 DataStore → 进入首页；
 * 以及向导可重跑、DataStore 读写清除、设备档案页的降级文案（tasks 3.5 / 3.6）。
 *
 * 真机是一加 11，无法改 Build；这里用假身份 + 隔离的 DataStore 文件驱动同一套 UI 与根闸门。
 */
@RunWith(AndroidJUnit4::class)
class DeviceSetupWizardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private val catalog get() = (context.applicationContext as GouyingApplication).container.deviceProfileCatalog

    private val xiaomiIdentity = DeviceIdentity("Xiaomi", "Xiaomi", "23127PN0CC", "fuxi")

    private fun isolatedStore(fileName: String): DeviceSetupStore =
        DataStoreDeviceSetupStore(context, fileName = fileName)

    private fun waitForTag(tag: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun genericFirstLaunchWizardSavesRecordAndRerunWorks() {
        val store = isolatedStore("device_setup_test_wizard")
        runBlocking { store.clear() }

        composeRule.setContent {
            GouyingTheme {
                GouyingAppRoot(
                    deviceSetupStore = store,
                    catalog = catalog,
                    capabilityProbe = UnavailableCameraCapabilityProbe,
                    identity = xiaomiIdentity,
                )
            }
        }
        waitForTag("screen_device_setup")

        // 第 1 问：品牌
        composeRule.onNodeWithTag("device_setup_progress").assertIsDisplayed()
        composeRule.onNodeWithText("第 1 / 3 问").assertIsDisplayed()
        composeRule.onNodeWithText("你的手机是什么品牌？").assertIsDisplayed()
        composeRule.onNodeWithTag("device_setup_option_1").performClick() // 小米

        // 第 2 问：专业模式
        composeRule.onNodeWithText("第 2 / 3 问").assertIsDisplayed()
        composeRule.onNodeWithText("你的相机有专业模式吗？").assertIsDisplayed()
        composeRule.onNodeWithTag("device_setup_option_0").performClick() // 有

        // 第 3 问：2x 镜头
        composeRule.onNodeWithText("第 3 / 3 问").assertIsDisplayed()
        composeRule.onNodeWithText("你的手机有 2x 镜头吗？").assertIsDisplayed()
        composeRule.onNodeWithTag("device_setup_option_1").performClick() // 没有

        // 结果页 → 确认
        composeRule.onNodeWithText("小米 · 通用档案已生成").assertIsDisplayed()
        composeRule.onNodeWithText("品牌：小米 · 专业模式：有 · 2x 镜头：没有").assertIsDisplayed()
        composeRule.onNodeWithTag("device_setup_confirm").performClick()
        waitForTag("screen_home")
        composeRule.onNodeWithTag("screen_home").assertIsDisplayed()

        val record = runBlocking { store.read() }
        assertNotNull("向导结果应写入 DataStore", record)
        assertEquals("generic", record!!.profileId)
        assertEquals("小米", record.brand)
        assertEquals(true, record.hasProMode)
        assertEquals(false, record.hasTelephoto2x)
        assertEquals(DeviceSetupSource.WIZARD, record.source)

        // 重跑：我的 → 重新运行设备自检 → 结果页可「重新回答」→ 改答案 → 保存并返回「我的」
        composeRule.onNodeWithTag("tab_profile").performClick()
        waitForTag("screen_profile")
        composeRule.onNodeWithTag("profile_rerun_device_setup").performClick()
        waitForTag("screen_device_setup")
        composeRule.onNodeWithText("小米 · 通用档案已生成").assertIsDisplayed()
        composeRule.onNodeWithTag("device_setup_restart").performClick()
        composeRule.onNodeWithText("第 1 / 3 问").assertIsDisplayed()
        composeRule.onNodeWithTag("device_setup_option_2").performClick() // 华为
        composeRule.onNodeWithTag("device_setup_option_1").performClick() // 没有专业模式
        composeRule.onNodeWithTag("device_setup_option_0").performClick() // 有 2x 镜头
        composeRule.onNodeWithText("华为 · 通用档案已生成").assertIsDisplayed()
        composeRule.onNodeWithTag("device_setup_confirm").performClick()
        waitForTag("screen_profile")

        val updated = runBlocking { store.read() }
        assertNotNull(updated)
        assertEquals("generic", updated!!.profileId)
        assertEquals("华为", updated.brand)
        assertEquals(false, updated.hasProMode)
        assertEquals(true, updated.hasTelephoto2x)
        assertEquals(DeviceSetupSource.WIZARD, updated.source)
    }

    @Test
    fun genericRerunCanCancelBackToProfile() {
        val store = isolatedStore("device_setup_test_cancel")
        runBlocking {
            store.clear()
            store.save(DeviceSetupRecord.fromWizard(GenericDeviceAnswers("小米", true, false), nowMs = 500L))
        }
        composeRule.setContent {
            GouyingTheme {
                GouyingAppRoot(
                    deviceSetupStore = store,
                    catalog = catalog,
                    capabilityProbe = UnavailableCameraCapabilityProbe,
                    identity = xiaomiIdentity,
                )
            }
        }
        waitForTag("screen_home")

        composeRule.onNodeWithTag("tab_profile").performClick()
        waitForTag("screen_profile")
        composeRule.onNodeWithTag("profile_rerun_device_setup").performClick()
        waitForTag("screen_device_setup")
        composeRule.onNodeWithTag("device_setup_cancel").performClick()
        waitForTag("screen_profile")
        composeRule.onNodeWithTag("screen_profile").assertIsDisplayed()

        // 取消不改动原记录
        val record = runBlocking { store.read() }
        assertEquals(DeviceSetupRecord.fromWizard(GenericDeviceAnswers("小米", true, false), nowMs = 500L), record)
    }

    @Test
    fun dataStoreStorePersistsAndClearsRecord() = runBlocking {
        val store = isolatedStore("device_setup_test_store")
        store.clear()
        assertNull(store.read())

        val wizardRecord = DeviceSetupRecord(
            profileId = "generic",
            brand = "华为",
            hasProMode = true,
            hasTelephoto2x = false,
            source = DeviceSetupSource.WIZARD,
            completedAtEpochMs = 987654321L,
        )
        store.save(wizardRecord)
        assertEquals(wizardRecord, store.read())
        assertEquals(wizardRecord, store.record.first())

        val curatedRecord = DeviceSetupRecord.curatedOnePlus11(nowMs = 111L)
        store.save(curatedRecord)
        assertEquals(curatedRecord, store.read())

        store.clear()
        assertNull(store.read())
    }

    @Test
    fun deviceProfileScreenShowsDegradedLessonsForUnsupportedGenericDevice() {
        val answers = GenericDeviceAnswers("小米", hasProMode = false, hasTelephoto2x = false)
        composeRule.setContent {
            GouyingTheme {
                DeviceProfileScreen(
                    identity = xiaomiIdentity,
                    catalog = catalog,
                    answers = answers,
                    probe = UnavailableCameraCapabilityProbe,
                    onBack = {},
                )
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("本机参数：未探测").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("小米 · 通用档案").assertIsDisplayed()
        composeRule.onNodeWithText("未能读取本机参数范围，实际以系统相机为准").assertIsDisplayed()
        composeRule.onNodeWithTag("device_profile_probe_notice").assertIsDisplayed()

        // 数值范围未探测时不编造
        composeRule.onNodeWithText("ISO 范围").assertIsDisplayed()
        assertTrue(
            composeRule.onAllNodesWithText("未探测").fetchSemanticsNodes().isNotEmpty(),
        )

        // 缺模式降级文案（可阅读、不可完成）与长曝光替代方案
        assertTrue(
            "应显示「你的机型暂无此模式，可看原理与替代方案」",
            composeRule.onAllNodesWithText("你的机型暂无此模式，可看原理与替代方案").fetchSemanticsNodes().isNotEmpty(),
        )
        assertTrue(
            "应显示长曝光替代方案",
            composeRule.onAllNodesWithText("替代方案：用构影内置相机的专业模式，把快门调到 1/2 秒或更长，配合三脚架或固定支撑").fetchSemanticsNodes().isNotEmpty(),
        )
        assertTrue(
            "无手动参数时应显示「本机不支持手动参数」",
            composeRule.onAllNodesWithText("本机不支持手动参数").fetchSemanticsNodes().isNotEmpty(),
        )
        composeRule.onNodeWithTag("device_profile_lesson_L2-05").assertExists()
        // 未探测到后置摄像头 → 不展示虚构镜头
        composeRule.onNodeWithText("暂无镜头信息（未探测到后置摄像头）").assertExists()
        runBlocking { assertEquals(ProbeStatus.FAILED, UnavailableCameraCapabilityProbe.probe().status) }
    }
}
