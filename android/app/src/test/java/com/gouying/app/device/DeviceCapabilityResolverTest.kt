package com.gouying.app.device

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 档案合并规则（tasks 3.4）：
 * 数值范围以探测为准、叙事与模式清单以档案为准；
 * 覆盖一加 11 完整能力、通用机型缺 RAW、探测失败三种情况。
 */
class DeviceCapabilityResolverTest {

    private val resolver = DeviceCapabilityResolver()

    @Test
    fun onePlus11FullCapabilitiesPreferProbeForRangesAndProfileForNarrative() {
        val resolved = resolver.resolve(
            profile = DeviceTestFixtures.onePlusProfile,
            probe = DeviceTestFixtures.fullOnePlusProbe(),
            answers = null,
        )

        assertEquals("oneplus11", resolved.profileId)
        assertEquals("一加 11 · 精编课程已适配", resolved.displayName)
        assertTrue(resolved.isCurated)
        assertEquals(ProbeStatus.PROBED, resolved.probeStatus)
        assertNull(resolved.probeMessage)
        assertNull(resolved.probeFailureReason)

        // 数值范围来自探测（探测的 ISO 100–6400 与 EV 步长 0.5；数码变焦 10x 覆盖档案的 20x 叙事值）
        assertEquals(100..6400, resolved.isoRange)
        assertEquals(RangeOrigin.PROBED, resolved.isoOrigin)
        assertEquals(100_000L..1_000_000_000L, resolved.exposureTimeRangeNs)
        assertEquals(RangeOrigin.PROBED, resolved.exposureOrigin)
        assertNotNull(resolved.evRange)
        assertEquals(RangeOrigin.PROBED, resolved.evOrigin)
        assertEquals(0.5f, resolved.evStep!!, 0.0001f)
        assertEquals(10f, resolved.maxDigitalZoom!!, 0.0001f)
        assertEquals(setOf(AwbMode.AUTO, AwbMode.DAYLIGHT), resolved.awbModes)
        assertEquals(listOf(5.7f), resolved.focalLengthsMm)
        assertTrue(resolved.hasFlash)
        assertEquals("0", resolved.primaryCameraId)
        assertEquals(1, resolved.lensCount)

        // 能力：探测 + 档案
        assertTrue(resolved.supportsRaw)
        assertTrue(resolved.supportsProMode)
        assertTrue(resolved.supportsManualExposure)
        assertTrue(resolved.supportsLongExposure)
        assertTrue(resolved.hasUltraWide)
        assertTrue(resolved.hasTelephoto2x)

        // 特色模式清单来自精编档案（叙事）
        listOf(
            SpecialMode.XPAN,
            SpecialMode.MOVIE,
            SpecialMode.SLOW_MOTION,
            SpecialMode.LONG_EXPOSURE,
            SpecialMode.MULTI_VIEW,
            SpecialMode.TILT_SHIFT,
            SpecialMode.MACRO,
            SpecialMode.NIGHT,
            SpecialMode.PANORAMA,
            SpecialMode.PORTRAIT,
            SpecialMode.TIME_LAPSE,
            SpecialMode.RAW,
            SpecialMode.HIGH_RES,
        ).forEach { mode ->
            assertTrue("一加 11 精编档案应包含 $mode", mode in resolved.specialModes)
        }

        // 三颗镜头的等效焦距（长焦写区间，超广角标未验证）
        assertEquals(3, resolved.lensFocalEquivalents.size)
        val main = resolved.lensFocalEquivalents.first { it.role == LensRole.MAIN }
        assertEquals(24.0, main.equivalentMinMm!!, 0.0001)
        assertEquals(24.0, main.equivalentMaxMm!!, 0.0001)
        assertTrue(main.verified)
        assertEquals(LensOrigin.PROFILE, main.origin)

        val ultraWide = resolved.lensFocalEquivalents.first { it.role == LensRole.ULTRA_WIDE }
        assertEquals(14.0, ultraWide.equivalentMinMm!!, 0.0001)
        assertFalse("超广角等效焦距为换算参考值，应标未验证", ultraWide.verified)

        val tele = resolved.lensFocalEquivalents.first { it.role == LensRole.TELEPHOTO }
        assertEquals(46.0, tele.equivalentMinMm!!, 0.0001)
        assertEquals(48.0, tele.equivalentMaxMm!!, 0.0001)
        assertTrue(tele.optical)
        assertEquals("人像长焦 约 46–48mm（2 倍光学变焦）", tele.label)
    }

    @Test
    fun genericDeviceWithoutRawIsNotClaimedToSupportRaw() {
        val answers = GenericDeviceAnswers("小米", hasProMode = true, hasTelephoto2x = false)
        val generic = genericProfile(answers)
        val resolved = resolver.resolve(
            profile = generic,
            probe = DeviceTestFixtures.genericNoRawProbe(),
            answers = answers,
        )

        assertEquals("generic", resolved.profileId)
        assertEquals("小米 · 通用档案", resolved.displayName)
        assertFalse(resolved.isCurated)
        assertEquals(ProbeStatus.PROBED, resolved.probeStatus)
        assertNull(resolved.probeMessage)

        // 探测结果为准：无 RAW、无长曝光、无高速视频
        assertFalse(resolved.supportsRaw)
        assertFalse(resolved.supportsLongExposure)
        assertTrue(resolved.specialModes.isEmpty())
        assertTrue(resolved.supportsManualSensorProbeDerived())
        assertTrue(resolved.supportsProMode)
        assertTrue(resolved.supportsManualExposure)
        assertEquals(100..3200, resolved.isoRange)
        assertEquals(RangeOrigin.PROBED, resolved.isoOrigin)
        assertEquals(24f, resolved.lensFocalEquivalents.first().equivalentMinMm!!.toFloat(), 0.0001f)
        assertEquals(LensOrigin.PROBE, resolved.lensFocalEquivalents.first().origin)
        assertFalse("探测推导的镜头焦距均标未验证", resolved.lensFocalEquivalents.first().verified)
        assertEquals("主摄 约24mm（探测）", resolved.lensFocalEquivalents.first().label)
        assertFalse(resolved.hasUltraWide)
        assertFalse("只有一颗 24mm 镜头时不应判 2x", resolved.hasTelephoto2x)
    }

    @Test
    fun genericDeviceDerivesUltraWideAndTelephotoFromProbedLenses() {
        val probe = DeviceTestFixtures.snapshot(
            DeviceTestFixtures.probedCamera(cameraId = "0", equivalentFocalLengthsMm = listOf(24f)),
            DeviceTestFixtures.probedCamera(cameraId = "1", equivalentFocalLengthsMm = listOf(14f)),
            DeviceTestFixtures.probedCamera(cameraId = "2", equivalentFocalLengthsMm = listOf(47f)),
        )
        val resolved = resolver.resolve(genericProfile(null), probe, GenericDeviceAnswers("其他品牌", hasProMode = true, hasTelephoto2x = false))

        assertEquals(3, resolved.lensCount)
        assertEquals(3, resolved.lensFocalEquivalents.size)
        assertEquals(listOf(LensRole.MAIN, LensRole.ULTRA_WIDE, LensRole.TELEPHOTO), resolved.lensFocalEquivalents.map { it.role })
        assertEquals("主摄 约24mm（探测）", resolved.lensFocalEquivalents[0].label)
        assertEquals("超广角 约14mm（探测）", resolved.lensFocalEquivalents[1].label)
        assertEquals("人像长焦 约47mm（探测）", resolved.lensFocalEquivalents[2].label)
        assertFalse(resolved.lensFocalEquivalents[0].optical)
        assertTrue(resolved.lensFocalEquivalents[1].optical)
        assertTrue(resolved.lensFocalEquivalents[2].optical)
        assertTrue(resolved.hasUltraWide)
        assertTrue(resolved.hasTelephoto2x)
    }

    @Test
    fun probeFailureFallsBackToProfileAndMarksUnprobed() {
        val failed = CameraProbeSnapshot.failed("未探测：相机服务不可用（2）")
        val resolved = resolver.resolve(DeviceTestFixtures.onePlusProfile, failed, null)

        assertEquals(ProbeStatus.FAILED, resolved.probeStatus)
        assertEquals(ResolvedCapabilities.PROBE_FAILED_NOTICE, resolved.probeMessage)
        assertEquals("未能读取本机参数范围，实际以系统相机为准", resolved.probeMessage)
        assertEquals(failed.failureReason, resolved.probeFailureReason)

        // 档案无参考范围（决策 3 不写未核实 OEM 数值）→ UNAVAILABLE，绝不编造数值
        assertNull(resolved.isoRange)
        assertEquals(RangeOrigin.UNAVAILABLE, resolved.isoOrigin)
        assertNull(resolved.exposureTimeRangeNs)
        assertEquals(RangeOrigin.UNAVAILABLE, resolved.exposureOrigin)
        assertNull(resolved.evRange)
        assertEquals(RangeOrigin.UNAVAILABLE, resolved.evOrigin)
        assertNull(resolved.primaryCameraId)
        assertFalse("未探测时不声称有闪光灯", resolved.hasFlash)

        // 叙事与模式清单仍以档案为准
        assertTrue(resolved.supportsRaw)
        assertTrue(resolved.supportsProMode)
        assertTrue(resolved.supportsManualExposure)
        assertTrue(resolved.supportsLongExposure)
        assertTrue(resolved.hasUltraWide)
        assertTrue(resolved.hasTelephoto2x)
        assertTrue(SpecialMode.XPAN in resolved.specialModes)
        assertTrue(SpecialMode.LONG_EXPOSURE in resolved.specialModes)
        assertEquals(3, resolved.lensCount)
        assertEquals(LensOrigin.PROFILE, resolved.lensFocalEquivalents.first().origin)
        assertEquals(20f, resolved.maxDigitalZoom!!, 0.0001f)
    }

    @Test
    fun genericProbeFailureUsesWizardAnswersAsFallback() {
        val failed = CameraProbeSnapshot.failed("未探测：没有读取相机参数的权限")
        val answers = GenericDeviceAnswers("华为", hasProMode = true, hasTelephoto2x = true)
        val resolved = resolver.resolve(genericProfile(answers), failed, answers)

        assertEquals(ProbeStatus.FAILED, resolved.probeStatus)
        assertEquals(ResolvedCapabilities.PROBE_FAILED_NOTICE, resolved.probeMessage)
        assertNull(resolved.isoRange)
        assertEquals(RangeOrigin.UNAVAILABLE, resolved.isoOrigin)
        assertFalse(resolved.supportsRaw)
        assertTrue("向导答案兜底：有专业模式", resolved.supportsProMode)
        assertTrue(resolved.supportsManualExposure)
        assertTrue("向导答案兜底：有 2x 镜头", resolved.hasTelephoto2x)
        assertFalse(resolved.hasUltraWide)
        assertFalse(resolved.supportsLongExposure)
        assertTrue(resolved.specialModes.isEmpty())
        assertTrue(resolved.lensFocalEquivalents.isEmpty())
        assertEquals(0, resolved.lensCount)

        val noPro = GenericDeviceAnswers("其他品牌", hasProMode = false, hasTelephoto2x = false)
        val resolvedNoPro = resolver.resolve(genericProfile(noPro), failed, noPro)
        assertFalse(resolvedNoPro.supportsProMode)
        assertFalse(resolvedNoPro.supportsManualExposure)
        assertFalse(resolvedNoPro.hasTelephoto2x)
    }

    @Test
    fun profileReferenceRangesAreUsedOnlyWhenProbeFails() {
        val withReference = DeviceTestFixtures.onePlusProfile.copy(
            referenceRanges = ReferenceRanges(isoRange = 50..3200, exposureTimeRangeNs = 1_000_000L..500_000_000L),
        )
        val failed = CameraProbeSnapshot.failed("未探测：相机被占用")
        val resolvedFallback = resolver.resolve(withReference, failed, null)
        assertEquals(50..3200, resolvedFallback.isoRange)
        assertEquals(RangeOrigin.PROFILE_REFERENCE, resolvedFallback.isoOrigin)
        assertEquals(1_000_000L..500_000_000L, resolvedFallback.exposureTimeRangeNs)
        assertEquals(RangeOrigin.PROFILE_REFERENCE, resolvedFallback.exposureOrigin)

        val resolvedProbed = resolver.resolve(withReference, DeviceTestFixtures.fullOnePlusProbe(), null)
        assertEquals("探测成功时以探测为准，不用参考范围", 100..6400, resolvedProbed.isoRange)
        assertEquals(RangeOrigin.PROBED, resolvedProbed.isoOrigin)
    }

    private fun ResolvedCapabilities.supportsManualSensorProbeDerived(): Boolean = supportsManualExposure
}
