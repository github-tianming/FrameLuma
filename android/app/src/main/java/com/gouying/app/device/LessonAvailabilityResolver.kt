package com.gouying.app.device

/**
 * 课时适配层（tasks 3.5；specs/device-capability-profile「按设备能力编排课程」）。
 *
 * 输入 [ResolvedCapabilities]，输出每节课在本机上的形态：
 * - [LessonVisibility.FULL]：本机完整支持，可阅读并可标记完成；
 * - [LessonVisibility.DEGRADED_READ_ONLY]：本机缺模式 / 能力，标「你的机型暂无此模式，可看原理与替代方案」，
 *   可阅读但**不可标记完成**（[LessonAvailability.canComplete] = false）；
 * - [LessonVisibility.NOT_PROVIDED]：本机不支持手动参数，该课不在本机课程中提供（标「本机不支持手动参数」）。
 *
 * 课程内容本体由 tasks 5.x / 6.x / 8.x 写入 `curriculum.json`；这里只维护「设备能力 → 课时形态」
 * 的规则与受设备能力影响的课时目录（[LessonRequirementCatalog]），后续由课程引擎按 lessonId 复用。
 */
enum class LessonCapability(val label: String) {
    MANUAL_EXPOSURE("手动曝光参数"),
    PRO_MODE("专业模式"),
    RAW("RAW"),
    ULTRA_WIDE("超广角镜头"),
    TELEPHOTO_2X("2 倍镜头"),
    LONG_EXPOSURE("长曝光"),
    XPAN("XPAN"),
    MOVIE("电影模式"),
    SLOW_MOTION("慢动作"),
    MULTI_VIEW("多景录像"),
    TILT_SHIFT("移轴"),
    MACRO("微距"),
    PANORAMA("全景"),
    TIME_LAPSE("延时摄影"),
    HIGH_RES("高像素"),
}

enum class LessonVisibility { FULL, DEGRADED_READ_ONLY, NOT_PROVIDED }

data class LessonRequirement(
    val lessonId: String,
    val title: String,
    val module: String,
    /** 全部满足才算完整可用；任一缺失即按 [readOnlyWhenMissing] 降级。 */
    val required: Set<LessonCapability>,
    /** true：缺能力时保留可读 + 替代方案（不可完成）；false：不提供该课（如无手动参数时的实验台手动课）。 */
    val readOnlyWhenMissing: Boolean = true,
    /** 缺能力时的替代方案文案（来自 spec 场景）；为空时用通用兜底文案。 */
    val alternative: String? = null,
)

data class LessonAvailability(
    val lessonId: String,
    val title: String,
    val module: String,
    val visibility: LessonVisibility,
    /** 不支持项不可标记完成（DEGRADED_READ_ONLY / NOT_PROVIDED 均为 false）。 */
    val canComplete: Boolean,
    val notice: String?,
    val alternative: String?,
    val missing: Set<LessonCapability>,
)

class LessonAvailabilityResolver {

    fun resolve(requirement: LessonRequirement, capabilities: ResolvedCapabilities): LessonAvailability {
        val missing = requirement.required.filterNot { hasCapability(capabilities, it) }.toSet()
        if (missing.isEmpty()) {
            return LessonAvailability(
                lessonId = requirement.lessonId,
                title = requirement.title,
                module = requirement.module,
                visibility = LessonVisibility.FULL,
                canComplete = true,
                notice = null,
                alternative = null,
                missing = emptySet(),
            )
        }
        return if (requirement.readOnlyWhenMissing) {
            LessonAvailability(
                lessonId = requirement.lessonId,
                title = requirement.title,
                module = requirement.module,
                visibility = LessonVisibility.DEGRADED_READ_ONLY,
                canComplete = false,
                notice = NOTICE_MODE_UNAVAILABLE,
                alternative = requirement.alternative ?: DEFAULT_ALTERNATIVE,
                missing = missing,
            )
        } else {
            LessonAvailability(
                lessonId = requirement.lessonId,
                title = requirement.title,
                module = requirement.module,
                visibility = LessonVisibility.NOT_PROVIDED,
                canComplete = false,
                notice = NOTICE_MANUAL_UNSUPPORTED,
                alternative = requirement.alternative,
                missing = missing,
            )
        }
    }

    /** 按 [LessonRequirementCatalog.all] 的顺序解析全部受设备能力影响的课时。 */
    fun resolveAll(
        capabilities: ResolvedCapabilities,
        requirements: List<LessonRequirement> = LessonRequirementCatalog.all(),
    ): List<LessonAvailability> = requirements.map { resolve(it, capabilities) }

    fun hasCapability(capabilities: ResolvedCapabilities, capability: LessonCapability): Boolean = when (capability) {
        LessonCapability.MANUAL_EXPOSURE -> capabilities.supportsManualExposure
        LessonCapability.PRO_MODE -> capabilities.supportsProMode
        LessonCapability.RAW -> capabilities.supportsRaw
        LessonCapability.ULTRA_WIDE -> capabilities.hasUltraWide
        LessonCapability.TELEPHOTO_2X -> capabilities.hasTelephoto2x
        LessonCapability.LONG_EXPOSURE -> capabilities.supportsLongExposure
        LessonCapability.XPAN -> SpecialMode.XPAN in capabilities.specialModes
        LessonCapability.MOVIE -> SpecialMode.MOVIE in capabilities.specialModes
        LessonCapability.SLOW_MOTION -> SpecialMode.SLOW_MOTION in capabilities.specialModes
        LessonCapability.MULTI_VIEW -> SpecialMode.MULTI_VIEW in capabilities.specialModes
        LessonCapability.TILT_SHIFT -> SpecialMode.TILT_SHIFT in capabilities.specialModes
        LessonCapability.MACRO -> SpecialMode.MACRO in capabilities.specialModes
        LessonCapability.PANORAMA -> SpecialMode.PANORAMA in capabilities.specialModes
        LessonCapability.TIME_LAPSE -> SpecialMode.TIME_LAPSE in capabilities.specialModes
        LessonCapability.HIGH_RES -> SpecialMode.HIGH_RES in capabilities.specialModes
    }

    companion object {
        /** 缺模式时的降级文案（tasks 3.5 原文）。 */
        const val NOTICE_MODE_UNAVAILABLE: String = "你的机型暂无此模式，可看原理与替代方案"

        /** 缺手动参数时的文案（spec「通用课程缺少某项能力」原文）。 */
        const val NOTICE_MANUAL_UNSUPPORTED: String = "本机不支持手动参数"

        /** 替代方案通用兜底。 */
        const val DEFAULT_ALTERNATIVE: String = "可阅读原理，并用系统相机或构影内置相机完成同类练习"

        /** 长曝光的替代方案（spec「没有一加特色模式的机型」原文）。 */
        const val ALT_LONG_EXPOSURE: String =
            "用构影内置相机的专业模式，把快门调到 1/2 秒或更长，配合三脚架或固定支撑"

        /** 缺超广角 / 2x 镜头时的焦距课替代方案（spec「无超广角镜头的机型」原文 + 提示）。 */
        const val ALT_FOCAL_FALLBACK: String =
            "三分屏焦距实验只提供 1x 与 2x（或数码变焦）方案；数码变焦是裁切，画质会下降"
    }
}

/** 受设备能力影响的课时目录（标题与课时 id 取自 design.md 决策 11 课程大纲）。 */
object LessonRequirementCatalog {

    const val MODULE_LAB = "模块 1 · 专业模式实验室"
    const val MODULE_MODES = "模块 2 · 一加 11 模式图鉴"

    fun all(): List<LessonRequirement> = listOf(
        // ── 模块 1：专业模式实验室 ────────────────────────────────────────
        LessonRequirement(
            lessonId = "L1-01",
            title = "认识你的三颗镜头",
            module = MODULE_LAB,
            required = setOf(LessonCapability.ULTRA_WIDE, LessonCapability.TELEPHOTO_2X),
            alternative = LessonAvailabilityResolver.ALT_FOCAL_FALLBACK,
        ),
        LessonRequirement(
            lessonId = "L1-02",
            title = "ISO：噪点与亮度的交易",
            module = MODULE_LAB,
            required = setOf(LessonCapability.MANUAL_EXPOSURE),
            readOnlyWhenMissing = false,
        ),
        LessonRequirement(
            lessonId = "L1-03",
            title = "快门速度：定格与流动",
            module = MODULE_LAB,
            required = setOf(LessonCapability.MANUAL_EXPOSURE),
            readOnlyWhenMissing = false,
        ),
        LessonRequirement(
            lessonId = "L1-04",
            title = "白平衡：一张照片的情绪温度",
            module = MODULE_LAB,
            required = setOf(LessonCapability.MANUAL_EXPOSURE),
            readOnlyWhenMissing = false,
        ),
        LessonRequirement(
            lessonId = "L1-05",
            title = "对焦：把清晰留给谁",
            module = MODULE_LAB,
            required = setOf(LessonCapability.MANUAL_EXPOSURE),
            readOnlyWhenMissing = false,
        ),
        LessonRequirement(
            lessonId = "L1-06",
            title = "曝光补偿 EV：白加黑减",
            module = MODULE_LAB,
            required = setOf(LessonCapability.MANUAL_EXPOSURE),
            readOnlyWhenMissing = false,
        ),
        LessonRequirement(
            lessonId = "L1-07",
            title = "焦距与走位：三颗镜头怎么选",
            module = MODULE_LAB,
            required = setOf(LessonCapability.ULTRA_WIDE, LessonCapability.TELEPHOTO_2X),
            alternative = LessonAvailabilityResolver.ALT_FOCAL_FALLBACK,
        ),
        // L1-08 辅助线与构图只依赖屏幕辅助线，任何机型都完整可用（不写入需求表即视为 FULL）。
        LessonRequirement(
            lessonId = "L1-09",
            title = "RAW / RAW+ 与高像素",
            module = MODULE_LAB,
            required = setOf(LessonCapability.RAW),
            alternative = "可阅读 RAW 原理，改用 JPG 完成后期练习；构影内置相机将隐藏 RAW 选项",
        ),
        LessonRequirement(
            lessonId = "L1-10",
            title = "参数速查与一加专业模式自查",
            module = MODULE_LAB,
            required = setOf(LessonCapability.PRO_MODE),
            alternative = "对照你的系统相机界面完成自检；本机未探测到专业模式",
        ),

        // ── 模块 2：一加 11 模式图鉴 ──────────────────────────────────────
        LessonRequirement(
            lessonId = "L2-01",
            title = "人像（1x / 2x、虚化与光斑）",
            module = MODULE_MODES,
            required = setOf(LessonCapability.TELEPHOTO_2X),
            alternative = "用 1x 主摄走近拍摄，或用数码变焦 2x（画质会下降）",
        ),
        LessonRequirement(
            lessonId = "L2-02",
            title = "夜景（对比专业低 ISO 慢门）",
            module = MODULE_MODES,
            required = setOf(LessonCapability.PRO_MODE),
            alternative = LessonAvailabilityResolver.ALT_LONG_EXPOSURE,
        ),
        LessonRequirement(
            lessonId = "L2-03",
            title = "电影（4K30）",
            module = MODULE_MODES,
            required = setOf(LessonCapability.MOVIE),
            alternative = "用系统相机普通录像 4K 30fps 练习运镜与光影",
        ),
        LessonRequirement(
            lessonId = "L2-04",
            title = "慢动作（1080p240 / 720p480）",
            module = MODULE_MODES,
            required = setOf(LessonCapability.SLOW_MOTION),
            alternative = "用系统相机普通录像拍摄运动瞬间，观察快门与拖影的关系",
        ),
        LessonRequirement(
            lessonId = "L2-05",
            title = "长曝光（车水马龙 / 行云流水 / 光绘）",
            module = MODULE_MODES,
            required = setOf(LessonCapability.LONG_EXPOSURE),
            alternative = LessonAvailabilityResolver.ALT_LONG_EXPOSURE,
        ),
        LessonRequirement(
            lessonId = "L2-06",
            title = "XPAN（65:24 黑白 / 彩色）",
            module = MODULE_MODES,
            required = setOf(LessonCapability.XPAN),
            alternative = "用内置 AI 相机的 65:24 取景参考裁切，或用系统相册裁剪成 65:24",
        ),
        LessonRequirement(
            lessonId = "L2-07",
            title = "移轴",
            module = MODULE_MODES,
            required = setOf(LessonCapability.TILT_SHIFT),
            alternative = "用系统相册的虚化工具模拟移轴效果",
        ),
        LessonRequirement(
            lessonId = "L2-08",
            title = "全景",
            module = MODULE_MODES,
            required = setOf(LessonCapability.PANORAMA),
            alternative = "从左到右连拍多张，后期拼接或练习全景走位",
        ),
        LessonRequirement(
            lessonId = "L2-09",
            title = "延时摄影（4K30 / 1080p30）",
            module = MODULE_MODES,
            required = setOf(LessonCapability.TIME_LAPSE),
            alternative = "用构影内置相机间隔拍摄练习，或阅读原理与构图",
        ),
        LessonRequirement(
            lessonId = "L2-10",
            title = "多景录像（1080p30）",
            module = MODULE_MODES,
            required = setOf(LessonCapability.MULTI_VIEW),
            alternative = "用系统相机前后摄各录一段，再分屏对比",
        ),
        LessonRequirement(
            lessonId = "L2-11",
            title = "微距（3.5cm）",
            module = MODULE_MODES,
            required = setOf(LessonCapability.MACRO),
            alternative = "把镜头凑近到 5–10cm 并点击对焦，或用 2x 镜头拍细节",
        ),
        // L2-12 / L2-13 为通用能力（决策助手与同场对比），任何机型可用。
    )

    fun find(lessonId: String): LessonRequirement? = all().firstOrNull { it.lessonId == lessonId }
}
