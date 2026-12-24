package com.gouying.app.device

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 能力数值格式化（tasks 3.4 / 3.5 展示复用）。 */
class CapabilityFormatTest {

    @Test
    fun formatsExposureTimesFromFractionalSecondsToSeconds() {
        assertEquals("1/10000s", CapabilityFormat.exposureNs(100_000L))
        assertEquals("1/60s", CapabilityFormat.exposureNs(16_666_666L))
        assertEquals("1/2s", CapabilityFormat.exposureNs(500_000_000L))
        assertEquals("1.0s", CapabilityFormat.exposureNs(1_000_000_000L))
        assertEquals("2.0s", CapabilityFormat.exposureNs(2_000_000_000L))
        assertEquals("—", CapabilityFormat.exposureNs(0L))
    }

    @Test
    fun formatsRangesAndUnavailablePlaceholders() {
        assertEquals("1/10000s – 1/2s", CapabilityFormat.exposureRange(100_000L..500_000_000L))
        assertEquals("100 – 6400", CapabilityFormat.isoRange(100..6400))
        assertEquals("未探测", CapabilityFormat.isoRange(null))
        assertEquals("未探测", CapabilityFormat.exposureRange(null))
        assertEquals("未探测", CapabilityFormat.evRange(null, null))
        assertEquals("-2.0 – 2.0 EV（步长 0.17 EV）", CapabilityFormat.evRange(-2f..2f, 0.1667f))
        assertEquals("-2.0 – 2.0 EV", CapabilityFormat.evRange(-2f..2f, null))
        assertEquals("最高 10.0 倍数码变焦", CapabilityFormat.zoom(10f))
        assertEquals("未探测", CapabilityFormat.zoom(null))
    }

    @Test
    fun unavailablePlaceholderIsUnprobedText() {
        assertEquals("未探测", CapabilityFormat.UNAVAILABLE)
        assertTrue(ResolvedCapabilities.PROBE_FAILED_NOTICE.contains("未能读取本机参数范围"))
    }
}
