package com.gouying.app.device

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * CameraCharacteristics 区间映射（tasks 3.3）：用伪造的 Characteristics 快照覆盖
 * 完整字段、非法区间、缺失字段、只保留后置摄像头与「未探测」回退。
 */
class CameraCapabilityProbeMappingTest {

    private fun raw(
        cameraId: String = "0",
        back: Boolean = true,
        iso: IntRange? = 100..12800,
        exposure: LongRange? = 100_000L..500_000_000L,
        aeSteps: IntRange? = -12..12,
        aeStep: Float? = 0.1667f,
        awb: Set<AwbMode> = setOf(AwbMode.AUTO, AwbMode.INCANDESCENT, AwbMode.FLUORESCENT, AwbMode.DAYLIGHT, AwbMode.CLOUDY_DAYLIGHT, AwbMode.SHADE),
        focal: List<Float> = listOf(5.71f),
        apertures: List<Float> = listOf(1.8f),
        maxZoom: Float? = 20f,
        caps: Set<CameraCapability> = setOf(
            CameraCapability.BACKWARD_COMPATIBLE,
            CameraCapability.MANUAL_SENSOR,
            CameraCapability.MANUAL_POST_PROCESSING,
            CameraCapability.RAW,
            CameraCapability.CONSTRAINED_HIGH_SPEED_VIDEO,
        ),
        flash: Boolean = true,
        sensor: SensorSizeMm? = SensorSizeMm(8.0f, 6.48f),
    ) = RawCameraCharacteristics(
        cameraId = cameraId,
        lensFacingBack = back,
        isoRange = iso,
        exposureTimeRangeNs = exposure,
        aeCompensationRangeSteps = aeSteps,
        aeCompensationStepEv = aeStep,
        awbModes = awb,
        focalLengthsMm = focal,
        apertures = apertures,
        maxDigitalZoom = maxZoom,
        capabilities = caps,
        flashAvailable = flash,
        sensorSizeMm = sensor,
    )

    @Test
    fun mapsFullCharacteristicsToRangesAndFlags() {
        val camera = CameraProbeMapper.map(raw())

        assertEquals("0", camera.cameraId)
        assertEquals(100..12800, camera.isoRange)
        assertEquals(100_000L..500_000_000L, camera.exposureTimeRangeNs)

        // EV 范围 = 原始档位 × step（-12 × 0.1667 ≈ -2.0，+12 × 0.1667 ≈ +2.0）
        val evRange = camera.evRange
        assertNotNull(evRange)
        assertEquals(-2.0004f, evRange!!.start, 0.001f)
        assertEquals(2.0004f, evRange.endInclusive, 0.001f)
        assertEquals(0.1667f, camera.evStep!!, 0.0001f)

        assertEquals(setOf(AwbMode.AUTO, AwbMode.INCANDESCENT, AwbMode.FLUORESCENT, AwbMode.DAYLIGHT, AwbMode.CLOUDY_DAYLIGHT, AwbMode.SHADE), camera.awbModes)
        assertEquals(listOf(5.71f), camera.focalLengthsMm)
        assertEquals(listOf(1.8f), camera.apertures)
        assertEquals(20f, camera.maxDigitalZoom!!, 0.0001f)

        assertTrue(camera.supportsManualSensor)
        assertTrue(camera.supportsManualPostProcessing)
        assertTrue(camera.supportsRaw)
        assertTrue(camera.supportsHighSpeedVideo)
        assertTrue(camera.flashAvailable)

        // 等效焦距 = 物理焦距 × 43.2666 / 传感器对角线（8.0×6.48 → 10.295mm → ×4.2 ≈ 24mm）
        assertEquals(1, camera.equivalentFocalLengthsMm.size)
        assertEquals(24f, camera.equivalentFocalLengthsMm.first(), 0.2f)

        assertTrue("完整 Characteristics 不应有 warning：${camera.warnings}", camera.warnings.isEmpty())
    }

    @Test
    fun invalidRangesBecomeNullWithWarnings() {
        val camera = CameraProbeMapper.map(
            raw(
                iso = 800..100,
                exposure = -5L..100L,
                aeSteps = 5..-5,
                maxZoom = 0.5f,
                sensor = SensorSizeMm(0f, 0f),
                focal = listOf(-1f, 5.71f, Float.NaN, 2.0f),
                apertures = listOf(0f, 2.2f, -3f),
            ),
        )

        assertNull(camera.isoRange)
        assertNull(camera.exposureTimeRangeNs)
        assertNull("step 有效但范围反了 → EV 范围无效", camera.evRange)
        assertEquals(0.1667f, camera.evStep!!, 0.0001f)
        assertNull(camera.maxDigitalZoom)
        assertTrue("非法焦距 / 光圈被过滤并排序", camera.focalLengthsMm == listOf(2.0f, 5.71f))
        assertEquals(listOf(2.2f), camera.apertures)
        assertTrue("没有有效传感器尺寸 → 无法换算等效焦距", camera.equivalentFocalLengthsMm.isEmpty())
        assertTrue(camera.warnings.any { it.contains("ISO") })
        assertTrue(camera.warnings.any { it.contains("曝光时间") })
        assertTrue(camera.warnings.any { it.contains("曝光补偿范围") })
        assertTrue(camera.warnings.any { it.contains("数码变焦") })
        assertTrue(camera.warnings.any { it.contains("传感器尺寸") })
    }

    @Test
    fun invalidStepDropsEvRangeOnly() {
        val camera = CameraProbeMapper.map(raw(aeStep = 0f))
        assertNull(camera.evStep)
        assertNull(camera.evRange)
        assertTrue(camera.warnings.any { it.contains("步长") })
        // 其它字段不受影响
        assertEquals(100..12800, camera.isoRange)
    }

    @Test
    fun missingFieldsStayNullWithoutWarnings() {
        val camera = CameraProbeMapper.map(
            raw(
                iso = null,
                exposure = null,
                aeSteps = null,
                aeStep = null,
                maxZoom = null,
                focal = emptyList(),
                apertures = emptyList(),
                sensor = null,
                caps = emptySet(),
                flash = false,
            ),
        )
        assertNull(camera.isoRange)
        assertNull(camera.exposureTimeRangeNs)
        assertNull(camera.evRange)
        assertNull(camera.evStep)
        assertNull(camera.maxDigitalZoom)
        assertNull(camera.sensorSizeMm)
        assertTrue(camera.focalLengthsMm.isEmpty())
        assertTrue(camera.equivalentFocalLengthsMm.isEmpty())
        assertFalse(camera.supportsRaw)
        assertFalse(camera.supportsManualSensor)
        assertFalse(camera.supportsHighSpeedVideo)
        assertFalse(camera.flashAvailable)
        assertTrue("字段缺失不等于非法，不应产生 warning：${camera.warnings}", camera.warnings.isEmpty())
    }

    @Test
    fun mapAllKeepsOnlyBackCamerasInOrder() {
        val cameras = CameraProbeMapper.mapAll(
            listOf(
                raw(cameraId = "0", back = true),
                raw(cameraId = "1", back = false),
                raw(cameraId = "2", back = true),
                raw(cameraId = "3", back = false),
            ),
        )
        assertEquals(listOf("0", "2"), cameras.map { it.cameraId })
    }

    @Test
    fun unavailableProbeReturnsFailedWithUnprobedReason() = runBlocking {
        val snapshot = UnavailableCameraCapabilityProbe.probe()
        assertEquals(ProbeStatus.FAILED, snapshot.status)
        assertFalse(snapshot.isProbed)
        assertTrue(snapshot.cameras.isEmpty())
        assertNull(snapshot.primaryCamera)
        assertEquals(UnavailableCameraCapabilityProbe.REASON, snapshot.failureReason)
        assertTrue("失败原因必须标明未探测", snapshot.failureReason!!.startsWith("未探测"))
    }
}
