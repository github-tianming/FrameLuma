package com.gouying.app.device

import java.util.Locale
import kotlin.math.roundToLong

/** 能力数值的展示格式化（纯 Kotlin，JVM 单测覆盖；设备档案页与参数面板共用）。 */
object CapabilityFormat {

    /** 曝光时间（纳秒）→ 可读字符串：≥1s 写「2.0s」，否则写「1/60s」式的分数秒。 */
    fun exposureNs(ns: Long): String {
        if (ns <= 0L) return "—"
        if (ns >= 1_000_000_000L) {
            return String.format(Locale.US, "%.1fs", ns / 1_000_000_000.0)
        }
        val denominator = (1_000_000_000.0 / ns).roundToLong()
        return "1/${denominator.coerceAtLeast(1)}s"
    }

    fun exposureRange(range: LongRange?): String {
        if (range == null) return UNAVAILABLE
        return "${exposureNs(range.first)} – ${exposureNs(range.last)}"
    }

    fun isoRange(range: IntRange?): String = range?.let { "${it.first} – ${it.last}" } ?: UNAVAILABLE

    fun evRange(range: ClosedFloatingPointRange<Float>?, step: Float?): String {
        if (range == null) return UNAVAILABLE
        val base = String.format(Locale.US, "%.1f – %.1f EV", range.start, range.endInclusive)
        return if (step != null) String.format(Locale.US, "%s（步长 %.2f EV）", base, step) else base
    }

    fun zoom(maxDigitalZoom: Float?): String =
        if (maxDigitalZoom != null) String.format(Locale.US, "最高 %.1f 倍数码变焦", maxDigitalZoom) else UNAVAILABLE

    const val UNAVAILABLE: String = "未探测"
}
