package com.gouying.app

import androidx.test.platform.app.InstrumentationRegistry
import com.gouying.app.device.DeviceSetupRecord
import com.gouying.app.device.DeviceSetupStore
import kotlinx.coroutines.runBlocking
import org.junit.rules.ExternalResource

/** 测试取应用级容器中的首启结果存储（与 MainActivity 使用同一个 DataStore 实例）。 */
internal fun appDeviceSetupStore(): DeviceSetupStore {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    return (context.applicationContext as GouyingApplication).container.deviceSetupStore
}

/**
 * 在 Activity 启动前把首启设备识别写成「已完成」（tasks 3.6 的首启闸门对既有导航 / 关于页测试的兼容）。
 * 必须用 `@get:Rule(order = 0)` 排在 createAndroidComposeRule 之前。
 */
class SeedCompletedDeviceSetupRule : ExternalResource() {
    override fun before() {
        runBlocking { appDeviceSetupStore().save(DeviceSetupRecord.curatedOnePlus11(nowMs = 1L)) }
    }
}

/** 在 Activity 启动前清空首启结果，用于验证「首次启动」展示引导页。 */
class ClearDeviceSetupRule : ExternalResource() {
    override fun before() {
        runBlocking { appDeviceSetupStore().clear() }
    }
}
