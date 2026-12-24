package com.gouying.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gouying.app.device.DeviceIdentity
import com.gouying.app.device.ProbeStatus
import com.gouying.app.device.RangeOrigin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 真机上的设备档案与相机能力探测（tasks 3.2 / 3.3 / 3.4）：
 * - 从 assets 解析 oneplus11.json 并按真实 Build 身份命中一加 11；
 * - Camera2 探测后置摄像头参数范围，并把结果打印出来供与系统相机专业模式滑块人工对照；
 * - 合并结果中数值范围与探测一致（数值范围以探测为准）。
 */
@RunWith(AndroidJUnit4::class)
class DeviceCapabilitiesInstrumentedTest {

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private val container get() = (context.applicationContext as GouyingApplication).container

    @Test
    fun bundledCatalogLoadsFromAssetsAndMatchesCurrentDevice() {
        val catalog = container.deviceProfileCatalog
        assertNull("assets/content/oneplus11.json 应解析成功：${catalog.loadFailure}", catalog.loadFailure)
        assertEquals(listOf("oneplus11"), catalog.curatedProfilesSnapshot.map { it.id })

        val identity = DeviceIdentity.current()
        println("DeviceCapabilities identity=$identity")
        val curated = catalog.curatedFor(identity)
        if (identity.manufacturer.equals("OnePlus", ignoreCase = true) && identity.model.equals("PHB110", ignoreCase = true)) {
            assertNotNull("PHB110（Build.DEVICE=${identity.device}）应命中一加 11 精编档案", curated)
            assertEquals("oneplus11", curated!!.id)
            assertTrue(curated.curated)
            assertEquals("一加 11 · 精编课程已适配", curated.displayName)
            assertEquals(3, curated.lenses.size)
        }
        // 未命中时回退通用档案且字段完整
        val generic = catalog.profileFor(DeviceIdentity("Unknown", "Unknown", "NOT_A_PHONE", "none"))
        assertEquals("generic", generic.id)
        assertEquals("通用档案", generic.displayName)
    }

    @Test
    fun realCameraProbeReturnsCharacteristicRanges() = runBlocking {
        val snapshot = container.cameraCapabilityProbe.probe()
        println("CameraCapabilityProbe status=${snapshot.status} failure=${snapshot.failureReason}")
        snapshot.cameras.forEach { camera ->
            println(
                "CameraCapabilityProbe camera=${camera.cameraId} iso=${camera.isoRange} " +
                    "exposureNs=${camera.exposureTimeRangeNs} ev=${camera.evRange} step=${camera.evStep} " +
                    "awb=${camera.awbModes} focalMm=${camera.focalLengthsMm} eqFocal=${camera.equivalentFocalLengthsMm} " +
                    "apertures=${camera.apertures} maxZoom=${camera.maxDigitalZoom} raw=${camera.supportsRaw} " +
                    "manualSensor=${camera.supportsManualSensor} manualPost=${camera.supportsManualPostProcessing} " +
                    "flash=${camera.flashAvailable} warnings=${camera.warnings}",
            )
        }

        assertEquals("真机应能读取后置摄像头参数（${snapshot.failureReason}）", ProbeStatus.PROBED, snapshot.status)
        assertTrue("应探测到至少一颗后置摄像头", snapshot.cameras.isNotEmpty())
        val primary = snapshot.primaryCamera!!
        assertNotNull("ISO 范围应来自探测", primary.isoRange)
        assertNotNull("曝光时间范围应来自探测", primary.exposureTimeRangeNs)
        assertTrue("物理焦距列表不应为空", primary.focalLengthsMm.isNotEmpty())
        assertNotNull("数码变焦上限应来自探测", primary.maxDigitalZoom)

        // 与档案合并：数值范围以探测为准
        val profile = container.deviceProfileCatalog.profileFor(DeviceIdentity.current())
        val resolved = container.deviceCapabilityResolver.resolve(profile, snapshot)
        assertEquals(ProbeStatus.PROBED, resolved.probeStatus)
        assertNull(resolved.probeMessage)
        assertEquals(primary.isoRange, resolved.isoRange)
        assertEquals(RangeOrigin.PROBED, resolved.isoOrigin)
        assertEquals(primary.exposureTimeRangeNs, resolved.exposureTimeRangeNs)
        assertEquals(RangeOrigin.PROBED, resolved.exposureOrigin)
        assertEquals(primary.evRange, resolved.evRange)
        assertEquals(primary.maxDigitalZoom, resolved.maxDigitalZoom)
        assertEquals(primary.cameraId, resolved.primaryCameraId)
        // 合并后的课时适配列表可完整生成（不崩溃）
        val lessons = container.lessonAvailabilityResolver.resolveAll(resolved)
        assertTrue(lessons.isNotEmpty())
    }
}
