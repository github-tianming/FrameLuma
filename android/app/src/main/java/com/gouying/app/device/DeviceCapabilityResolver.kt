package com.gouying.app.device

import java.util.Locale

/**
 * 档案 + 运行时探测的合并（tasks 3.4；design.md 决策 3）。
 *
 * 规则：
 * - **数值范围以探测为准**：ISO / 曝光时间 / 曝光补偿 / AWB 模式 / 焦距 / 数码变焦上限 / 闪光灯 /
 *   RAW 能力取自 [CameraProbeSnapshot]；探测失败时若有档案参考范围（[DeviceProfile.referenceRanges]）
 *   才回退，否则标 [RangeOrigin.UNAVAILABLE] 并给提示「未能读取本机参数范围，实际以系统相机为准」。
 *   一加 11 档案按决策 3 不写未核实的 OEM 数值，所以参考范围为空，绝不编造。
 * - **叙事与模式清单以档案为准**：精编档案列出的模式 / 特性（XPAN、电影、慢动作、长曝光、多景录像…）
 *   直接成为 [ResolvedCapabilities.specialModes]；通用机型的特色模式只能由探测结果推导
 *   （RAW 能力、最长曝光时间 ≥ 0.5s 判长曝光、高速视频能力判慢动作）。
 * - 三问向导答案 [GenericDeviceAnswers] 仅在通用机型且探测无法给出结论时兜底
 *   （是否支持专业模式、是否有 2x 镜头）。
 */
enum class RangeOrigin { PROBED, PROFILE_REFERENCE, UNAVAILABLE }

enum class SpecialMode(val label: String) {
    NIGHT("夜景"),
    PANORAMA("全景"),
    PORTRAIT("人像"),
    TIME_LAPSE("延时摄影"),
    SLOW_MOTION("慢动作"),
    MOVIE("电影"),
    LONG_EXPOSURE("长曝光"),
    MULTI_VIEW("多景录像"),
    TILT_SHIFT("移轴"),
    XPAN("XPAN"),
    MACRO("微距"),
    RAW("RAW / RAW+"),
    HIGH_RES("高像素"),
}

enum class LensOrigin { PROFILE, PROBE }

/** 镜头等效焦距（课程 L1-01 / L1-07 的三镜头依据）。 */
data class LensFocalEquivalent(
    val role: LensRole,
    val label: String,
    val equivalentMinMm: Double?,
    val equivalentMaxMm: Double?,
    val optical: Boolean,
    /** false = 该等效焦距无法从官方资料直接确认（界面显示「未验证」）。 */
    val verified: Boolean,
    val origin: LensOrigin,
)

/** 合并后的设备能力：课程适配（[LessonAvailabilityResolver]）、参数面板与 AI 相机共用这一份结果。 */
data class ResolvedCapabilities(
    val profileId: String,
    val displayName: String,
    val isCurated: Boolean,
    val probeStatus: ProbeStatus,
    /** 探测失败时为 [PROBE_FAILED_NOTICE]，界面在参数面板提示；已探测为 null。 */
    val probeMessage: String?,
    val probeFailureReason: String?,
    val isoRange: IntRange?,
    val isoOrigin: RangeOrigin,
    val exposureTimeRangeNs: LongRange?,
    val exposureOrigin: RangeOrigin,
    val evRange: ClosedFloatingPointRange<Float>?,
    val evStep: Float?,
    val evOrigin: RangeOrigin,
    val awbModes: Set<AwbMode>,
    val focalLengthsMm: List<Float>,
    val maxDigitalZoom: Float?,
    val hasFlash: Boolean,
    val supportsRaw: Boolean,
    /** 系统相机是否有专业模式 / 是否具备手动曝光能力（叙事 + 探测综合）。 */
    val supportsProMode: Boolean,
    /** 内置专业相机能否手动改 ISO / 快门 / EV（探测优先）。 */
    val supportsManualExposure: Boolean,
    val supportsLongExposure: Boolean,
    val hasUltraWide: Boolean,
    val hasTelephoto2x: Boolean,
    val lensCount: Int,
    val lensFocalEquivalents: List<LensFocalEquivalent>,
    val specialModes: Set<SpecialMode>,
    val primaryCameraId: String?,
) {
    companion object {
        /** 探测失败时的统一提示（specs/device-capability-profile：探测失败场景）。 */
        const val PROBE_FAILED_NOTICE: String = "未能读取本机参数范围，实际以系统相机为准"
    }
}

class DeviceCapabilityResolver {

    fun resolve(
        profile: DeviceProfile,
        probe: CameraProbeSnapshot,
        answers: GenericDeviceAnswers? = null,
    ): ResolvedCapabilities {
        val primary = probe.primaryCamera
        val probed = probe.status == ProbeStatus.PROBED && primary != null

        val iso = when {
            probed && primary?.isoRange != null -> primary.isoRange to RangeOrigin.PROBED
            profile.referenceRanges?.isoRange != null -> profile.referenceRanges.isoRange to RangeOrigin.PROFILE_REFERENCE
            else -> null to RangeOrigin.UNAVAILABLE
        }
        val exposure = when {
            probed && primary?.exposureTimeRangeNs != null -> primary.exposureTimeRangeNs to RangeOrigin.PROBED
            profile.referenceRanges?.exposureTimeRangeNs != null ->
                profile.referenceRanges.exposureTimeRangeNs to RangeOrigin.PROFILE_REFERENCE
            else -> null to RangeOrigin.UNAVAILABLE
        }
        val ev = when {
            probed && primary?.evRange != null -> Triple(primary.evRange, primary.evStep, RangeOrigin.PROBED)
            else -> Triple(null, null, RangeOrigin.UNAVAILABLE)
        }

        val specialModes: Set<SpecialMode> = if (profile.curated) {
            curatedSpecialModes(profile)
        } else {
            genericSpecialModes(probed, primary)
        }

        val probeDerivedLenses = if (probed) deriveLensesFromProbe(probe.cameras) else emptyList()
        val profileLenses = profile.lenses.map { lens ->
            LensFocalEquivalent(
                role = lens.role,
                label = "${lens.roleLabel} ${lens.focalLengthLabel}",
                equivalentMinMm = lens.focalLengthEquivalentMm ?: lens.focalLengthEquivalentRangeMm?.start,
                equivalentMaxMm = lens.focalLengthEquivalentMm ?: lens.focalLengthEquivalentRangeMm?.endInclusive,
                optical = lens.zoomType == ZoomType.OPTICAL || lens.opticalZoom > 1.0,
                verified = lens.focalLengthVerified,
                origin = LensOrigin.PROFILE,
            )
        }
        val lensFocalEquivalents = if (profile.curated) profileLenses else probeDerivedLenses

        val hasUltraWide = if (profile.curated) {
            profile.lens(LensRole.ULTRA_WIDE) != null
        } else {
            probeDerivedLenses.any { it.role == LensRole.ULTRA_WIDE }
        }
        val hasTelephoto2x = if (profile.curated) {
            profile.lenses.any { it.role == LensRole.TELEPHOTO || it.opticalZoom >= 2.0 }
        } else {
            probeDerivedLenses.any { it.role == LensRole.TELEPHOTO } || answers?.hasTelephoto2x == true
        }

        val supportsProMode = profile.hasMode("pro") ||
            (probed && primary!!.supportsManualSensor && primary.supportsManualPostProcessing) ||
            (!probed && !profile.curated && answers?.hasProMode == true)
        val supportsManualExposure = when {
            probed -> primary!!.supportsManualSensor && primary.exposureTimeRangeNs != null
            profile.curated -> profile.hasMode("pro")
            else -> answers?.hasProMode == true
        }
        val supportsRaw = (probed && primary!!.supportsRaw) ||
            (profile.curated && (profile.hasFeature("raw") || SpecialMode.RAW in specialModes))

        val maxDigitalZoom = if (probed) {
            probe.cameras.mapNotNull { it.maxDigitalZoom }.maxOrNull()
        } else {
            profile.zoom?.maxDigitalZoom?.toFloat()
        }

        return ResolvedCapabilities(
            profileId = profile.id,
            displayName = profile.displayName,
            isCurated = profile.curated,
            probeStatus = if (probed) ProbeStatus.PROBED else ProbeStatus.FAILED,
            probeMessage = if (probed) null else ResolvedCapabilities.PROBE_FAILED_NOTICE,
            probeFailureReason = if (probed) null else probe.failureReason,
            isoRange = iso.first,
            isoOrigin = iso.second,
            exposureTimeRangeNs = exposure.first,
            exposureOrigin = exposure.second,
            evRange = ev.first,
            evStep = ev.second,
            evOrigin = ev.third,
            awbModes = primary?.awbModes ?: emptySet(),
            focalLengthsMm = primary?.focalLengthsMm ?: emptyList(),
            maxDigitalZoom = maxDigitalZoom,
            hasFlash = probed && probe.cameras.any { it.flashAvailable },
            supportsRaw = supportsRaw,
            supportsProMode = supportsProMode,
            supportsManualExposure = supportsManualExposure,
            supportsLongExposure = SpecialMode.LONG_EXPOSURE in specialModes,
            hasUltraWide = hasUltraWide,
            hasTelephoto2x = hasTelephoto2x,
            lensCount = if (probed) probe.cameras.size else profile.lenses.size,
            lensFocalEquivalents = lensFocalEquivalents,
            specialModes = specialModes,
            primaryCameraId = primary?.cameraId,
        )
    }

    private fun curatedSpecialModes(profile: DeviceProfile): Set<SpecialMode> {
        val result = linkedSetOf<SpecialMode>()
        profile.modes.forEach { mode -> MODE_TO_SPECIAL[mode.id]?.let(result::add) }
        profile.features.forEach { feature -> FEATURE_TO_SPECIAL[feature.id]?.let(result::add) }
        return result
    }

    private fun genericSpecialModes(probed: Boolean, primary: ProbedCamera?): Set<SpecialMode> {
        if (!probed || primary == null) return emptySet()
        val result = linkedSetOf<SpecialMode>()
        if (primary.supportsRaw) result += SpecialMode.RAW
        val maxExposureNs = primary.exposureTimeRangeNs?.last
        if (maxExposureNs != null && maxExposureNs >= MIN_LONG_EXPOSURE_NS) result += SpecialMode.LONG_EXPOSURE
        if (primary.supportsHighSpeedVideo) result += SpecialMode.SLOW_MOTION
        return result
    }

    /**
     * 通用机型的镜头由探测结果推导：第一颗后置摄像头视为主摄；
     * 等效焦距 ≤ 主摄 0.75 倍判超广角，≥ 主摄 1.6 倍判长焦（2x 以上）。
     */
    private fun deriveLensesFromProbe(cameras: List<ProbedCamera>): List<LensFocalEquivalent> {
        val mainEquiv = cameras.firstOrNull()?.equivalentFocalLengthsMm?.firstOrNull()?.toDouble()
        return cameras.mapIndexed { index, camera ->
            val equiv = camera.equivalentFocalLengthsMm.firstOrNull()?.toDouble()
            val role = when {
                index == 0 -> LensRole.MAIN
                equiv != null && mainEquiv != null && mainEquiv > 0.0 && equiv <= mainEquiv * 0.75 -> LensRole.ULTRA_WIDE
                equiv != null && mainEquiv != null && mainEquiv > 0.0 && equiv >= mainEquiv * 1.6 -> LensRole.TELEPHOTO
                else -> LensRole.MAIN
            }
            val label = when {
                equiv != null -> "${role.label} 约${formatFocal(equiv)}mm（探测）"
                else -> "后置摄像头 ${index + 1}（探测）"
            }
            LensFocalEquivalent(
                role = role,
                label = label,
                equivalentMinMm = equiv,
                equivalentMaxMm = equiv,
                optical = index > 0,
                verified = false,
                origin = LensOrigin.PROBE,
            )
        }
    }

    private fun formatFocal(value: Double): String {
        val rounded = kotlin.math.round(value)
        return if (kotlin.math.abs(value - rounded) < 0.05) rounded.toInt().toString() else String.format(Locale.US, "%.1f", value)
    }

    companion object {
        /** 长曝光判定阈值：0.5 秒（与 spec 的替代方案「快门调到 1/2 秒或更长」一致）。 */
        const val MIN_LONG_EXPOSURE_NS: Long = 500_000_000L

        private val MODE_TO_SPECIAL: Map<String, SpecialMode> = mapOf(
            "night" to SpecialMode.NIGHT,
            "panorama" to SpecialMode.PANORAMA,
            "portrait" to SpecialMode.PORTRAIT,
            "time_lapse" to SpecialMode.TIME_LAPSE,
            "slow_motion" to SpecialMode.SLOW_MOTION,
            "movie" to SpecialMode.MOVIE,
            "long_exposure" to SpecialMode.LONG_EXPOSURE,
            "multi_view" to SpecialMode.MULTI_VIEW,
            "tilt_shift" to SpecialMode.TILT_SHIFT,
            "xpan" to SpecialMode.XPAN,
            "macro" to SpecialMode.MACRO,
        )

        private val FEATURE_TO_SPECIAL: Map<String, SpecialMode> = mapOf(
            "raw" to SpecialMode.RAW,
            "high_res" to SpecialMode.HIGH_RES,
            "xpan_style" to SpecialMode.XPAN,
            "long_exposure" to SpecialMode.LONG_EXPOSURE,
            "tilt_shift" to SpecialMode.TILT_SHIFT,
            "macro_3_5cm" to SpecialMode.MACRO,
        )
    }
}
