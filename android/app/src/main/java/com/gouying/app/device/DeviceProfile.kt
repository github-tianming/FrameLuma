package com.gouying.app.device

import android.os.Build

/**
 * 设备影像档案数据模型（tasks 3.2；字段口径见 `design.md` 决策 3 与
 * `specs/device-capability-profile/spec.md`）。
 *
 * 约定：
 * - 只有官方规格 / 官方功能清单可核实的事实才写进精编档案；每条事实都带 [SpecSource]。
 * - 无法从官方资料确认的值写 `nullable` 或标 `verified = false`，界面据此显示「未验证」。
 * - 未核实的 OEM 滑块数值（ISO / 快门 / 白平衡范围）不进入档案，一律运行时探测。
 */
data class SpecSource(
    val id: String,
    val label: String,
    val url: String,
    val verified: Boolean,
)

/** 后置镜头角色。 */
enum class LensRole(val label: String) {
    MAIN("主摄"),
    ULTRA_WIDE("超广角"),
    TELEPHOTO("人像长焦"),
}

/** 变焦类型：定焦或光学变焦镜组（数码变焦由 [ZoomSpec.maxDigitalZoom] 描述）。 */
enum class ZoomType { FIXED, OPTICAL }

data class LensProfile(
    val id: String,
    val role: LensRole,
    val roleLabel: String,
    val sensor: String,
    val megapixels: Int?,
    val sensorSize: String?,
    val pixelSizeMicrons: Double?,
    val aperture: Double,
    /** 等效焦距（单值）；长焦等有争议的镜头写 [focalLengthEquivalentRangeMm] 并置 null。 */
    val focalLengthEquivalentMm: Double?,
    /** 等效焦距区间（如人像长焦「约 46–48mm」）；无争议时可为 null。 */
    val focalLengthEquivalentRangeMm: ClosedFloatingPointRange<Double>?,
    /** 界面展示用的等效焦距文案（长焦不写死单一数字）。 */
    val focalLengthLabel: String,
    /** false 表示该等效焦距无法从官方资料直接确认（如超广角由视场角换算），界面显示「未验证」。 */
    val focalLengthVerified: Boolean,
    val fieldOfViewDegrees: Double,
    val lensElements: String?,
    /** null = 官方资料未标注（未验证），不要臆断为 false。 */
    val hasOis: Boolean?,
    val hasAutofocus: Boolean,
    val autofocusType: String?,
    val sensorType: String?,
    val opticalZoom: Double,
    val zoomType: ZoomType,
    val supportsHighRes: Boolean,
    val macroMinDistanceCm: Double?,
    val source: SpecSource,
    val note: String?,
)

data class VideoProfile(
    val resolution: String,
    val fps: List<Int>,
    val source: SpecSource,
)

data class VideoSpecs(
    val recording: List<VideoProfile>,
    val slowMotion: List<VideoProfile>,
    val movieMode: List<VideoProfile>,
    val timeLapse: List<VideoProfile>,
    val multiView: List<VideoProfile>,
    val stabilization: String?,
    val source: SpecSource,
)

data class CameraModeEntry(val id: String, val label: String, val source: SpecSource)

data class ProfileFeature(val id: String, val label: String, val source: SpecSource)

data class ZoomSpec(val opticalZoom: Double, val maxDigitalZoom: Double, val source: SpecSource)

data class SystemSpec(val launch: String, val maxSupported: String, val source: SpecSource)

data class ProfileFact(val value: String, val source: SpecSource)

/** 规格冲突的处理记录（如超广角 115° vs 150°、长焦 46mm vs 48mm）。 */
data class ProfileDispute(
    val field: String,
    val adopted: String,
    val rejected: String?,
    val reason: String,
    val source: SpecSource,
)

/**
 * 档案里的参考范围（可选）。一加 11 档案按决策 3 不写任何未核实的 OEM 数值，
 * 因此为 null；探测失败时若无参考范围，解析结果标 `UNAVAILABLE` 并给出提示文案。
 */
data class ReferenceRanges(
    val isoRange: IntRange? = null,
    val exposureTimeRangeNs: LongRange? = null,
)

/**
 * 一台设备的影像档案。精编档案来自 `assets/content/oneplus11.json`；
 * 未命中机型由 [genericProfile] 生成通用档案（能力由运行时探测与三问向导补全）。
 */
data class DeviceProfile(
    val id: String,
    val curated: Boolean,
    val brand: String,
    val manufacturer: String,
    val marketingName: String,
    val tagline: String,
    val modelCodes: List<String>,
    val deviceCodes: List<String>,
    val sources: Map<String, SpecSource>,
    val chipset: ProfileFact?,
    val system: SystemSpec?,
    val lenses: List<LensProfile>,
    val zoom: ZoomSpec?,
    val video: VideoSpecs?,
    val modes: List<CameraModeEntry>,
    val features: List<ProfileFeature>,
    val disputes: List<ProfileDispute>,
    val editorialNotes: List<String>,
    val referenceRanges: ReferenceRanges? = null,
) {
    /** 档案展示名：精编为「一加 11 · 精编课程已适配」，通用为「小米 · 通用档案」。 */
    val displayName: String
        get() = when {
            curated -> "$marketingName · 精编课程已适配"
            brand.isNotBlank() && brand != "通用" -> "$brand · 通用档案"
            else -> "通用档案"
        }

    fun hasMode(id: String): Boolean = modes.any { it.id == id }

    fun hasFeature(id: String): Boolean = features.any { it.id == id }

    fun lens(role: LensRole): LensProfile? = lenses.firstOrNull { it.role == role }

    fun sourceOf(id: String): SpecSource? = sources[id]

    /**
     * 机型匹配：型号代号（PHB110 / CPH2447 / CPH2449 / CPH2451）或
     * Build.DEVICE 代号（国行 PHB110 的 Build.DEVICE 为 OP591BL1），忽略大小写。
     */
    fun matches(identity: DeviceIdentity): Boolean =
        modelCodes.any { it.equals(identity.model, ignoreCase = true) } ||
            deviceCodes.any { it.equals(identity.device, ignoreCase = true) }

    companion object {
        const val GENERIC_ID: String = "generic"
        const val ONEPLUS11_ID: String = "oneplus11"
    }
}

/** 运行时读取到的设备身份（`Build.MANUFACTURER / BRAND / MODEL / DEVICE`）。 */
data class DeviceIdentity(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
) {
    companion object {
        /** 当前真机身份；JVM 单测可直接构造假身份。 */
        fun current(): DeviceIdentity = DeviceIdentity(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            model = Build.MODEL.orEmpty(),
            device = Build.DEVICE.orEmpty(),
        )
    }
}

/** 三问向导的答案（品牌 / 是否支持专业模式 / 是否有 2x 镜头；tasks 3.6）。 */
data class GenericDeviceAnswers(
    val brand: String,
    val hasProMode: Boolean,
    val hasTelephoto2x: Boolean,
)

/** 通用档案：无精编档案可复用的机型，叙事字段为最少，能力以探测结果为准。 */
fun genericProfile(answers: GenericDeviceAnswers? = null): DeviceProfile {
    val brand = answers?.brand?.trim()?.takeIf { it.isNotEmpty() } ?: "通用"
    return DeviceProfile(
        id = DeviceProfile.GENERIC_ID,
        curated = false,
        brand = brand,
        manufacturer = brand,
        marketingName = "通用档案",
        tagline = "通用课程（由本机探测与自检生成）",
        modelCodes = emptyList(),
        deviceCodes = emptyList(),
        sources = emptyMap(),
        chipset = null,
        system = null,
        lenses = emptyList(),
        zoom = null,
        video = null,
        modes = emptyList(),
        features = emptyList(),
        disputes = emptyList(),
        editorialNotes = emptyList(),
    )
}
