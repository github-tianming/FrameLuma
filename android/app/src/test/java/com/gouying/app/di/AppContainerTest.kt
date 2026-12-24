package com.gouying.app.di

import com.gouying.app.device.DeviceIdentity
import com.gouying.app.device.DeviceProfile
import com.gouying.app.device.DeviceSetupRecord
import com.gouying.app.device.ProbeStatus
import com.gouying.app.device.UnavailableCameraCapabilityProbe
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * AppContainer 装配测试（tasks 1.3 / 3）。
 * 注意：settingsStore / database / perceptionEngine / aiProvider 四个业务槽位仍是
 * ScaffoldModules 占位对象（见 AppContainer KDoc）；设备能力槽位（tasks 3）为真实实现，
 * 无 Android 上下文时回退为内存 / 不可用实现，本测试验证这些回退安全且可构造。
 */
class AppContainerTest {

    private val environment = object : AppEnvironment {
        override val appId: String = "com.gouying.app"
        override val filesDir: File = File("build/tmp/gouying-container-test")
        override val isDebug: Boolean = true
    }

    @Test
    fun containerConstructsAllDependencySlots() {
        val container = AppContainer(environment)

        assertNotNull(container.appScope)
        assertNotNull(container.settingsStore)
        assertNotNull(container.database)
        assertNotNull(container.perceptionEngine)
        assertNotNull(container.aiProvider)
        assertNotNull(container.deviceProfileCatalog)
        assertNotNull(container.cameraCapabilityProbe)
        assertNotNull(container.deviceSetupStore)
        assertNotNull(container.deviceCapabilityResolver)
        assertNotNull(container.lessonAvailabilityResolver)
    }

    @Test
    fun dependencySlotsAreSingletonsWithinContainer() {
        val container = AppContainer(environment)

        assertSame(container.appScope, container.appScope)
        assertSame(container.settingsStore, container.settingsStore)
        assertSame(container.database, container.database)
        assertSame(container.perceptionEngine, container.perceptionEngine)
        assertSame(container.aiProvider, container.aiProvider)
        assertSame(container.deviceProfileCatalog, container.deviceProfileCatalog)
        assertSame(container.cameraCapabilityProbe, container.cameraCapabilityProbe)
        assertSame(container.deviceSetupStore, container.deviceSetupStore)
        assertSame(container.deviceCapabilityResolver, container.deviceCapabilityResolver)
        assertSame(container.lessonAvailabilityResolver, container.lessonAvailabilityResolver)
    }

    @Test
    fun separateContainersExposeTheirOwnScope() {
        val first = AppContainer(environment)
        val second = AppContainer(environment)

        assertNotSame(first.appScope, second.appScope)
    }

    @Test
    fun deviceSlotsUseSafeFallbacksInJvmEnvironment() {
        val container = AppContainer(environment)

        // 无 Android 上下文：读不到 assets → 精编档案为空，任何机型回退通用档案
        assertTrue(container.deviceProfileCatalog.curatedProfilesSnapshot.isEmpty())
        assertNull(container.deviceProfileCatalog.loadFailure)
        val profile = container.deviceProfileCatalog.profileFor(
            DeviceIdentity("OnePlus", "OnePlus", "PHB110", "OP591BL1"),
        )
        assertEquals(DeviceProfile.GENERIC_ID, profile.id)

        // 相机探测回退「未探测」
        val snapshot = runBlocking { container.cameraCapabilityProbe.probe() }
        assertEquals(ProbeStatus.FAILED, snapshot.status)
        assertEquals(UnavailableCameraCapabilityProbe.REASON, snapshot.failureReason)

        // 向导结果存储回退为内存实现：写 → 读 → 清
        val record = DeviceSetupRecord.curatedOnePlus11(nowMs = 1234L)
        runBlocking {
            assertNull(container.deviceSetupStore.read())
            container.deviceSetupStore.save(record)
            assertEquals(record, container.deviceSetupStore.read())
            container.deviceSetupStore.clear()
            assertNull(container.deviceSetupStore.read())
        }
    }
}
