package com.gouying.app.device

/**
 * 首启设备识别与三问向导的纯逻辑（tasks 3.6）。
 *
 * 分支规则：
 * - 命中一加 11 精编档案（PHB110 / CPH2447 / CPH2449 / CPH2451，或 Build.DEVICE 代号 OP591BL1）
 *   → [DeviceSetupBranch.Curated]：只提示「已为一加 11 编排课程」，点「开始学习」即完成；
 * - 其余机型 → [DeviceSetupBranch.Wizard]：三问向导（品牌 / 是否支持专业模式 / 是否有 2x 镜头），
 *   生成 [GenericDeviceAnswers] 并写入 [DeviceSetupStore]。
 *
 * 说明：spec 的另一处表述把三问写成「专业模式 / 超广角 / 特色模式」，tasks 3.6 明确为
 * 「品牌 / 是否支持专业模式 / 是否有 2x 镜头」；本实现按 tasks 3.6 执行，超广角与特色模式
 * 由运行时探测（[ResolvedCapabilities.hasUltraWide] / [ResolvedCapabilities.specialModes]）补齐。
 */
enum class DeviceSetupQuestion {
    BRAND,
    PRO_MODE,
    TELEPHOTO_2X,
}

/** 第一问的品牌选项（选「其他品牌」也写入通用档案，只影响展示文案）。 */
val GENERIC_BRAND_OPTIONS: List<String> = listOf("一加", "小米", "华为", "其他品牌")

sealed interface DeviceSetupBranch {
    /** 命中精编档案：显示「已为一加 11 编排课程」确认页。 */
    data class Curated(val profile: DeviceProfile) : DeviceSetupBranch

    /** 未命中精编档案：走三问向导。 */
    data object Wizard : DeviceSetupBranch
}

/** 把已保存的向导结果还原为通用机型答案；精编档案或字段不全时返回 null。 */
fun DeviceSetupRecord.toGenericAnswers(): GenericDeviceAnswers? {
    if (profileId != DeviceProfile.GENERIC_ID) return null
    val brandValue = brand ?: return null
    val proMode = hasProMode ?: return null
    val telephoto = hasTelephoto2x ?: return null
    return GenericDeviceAnswers(brand = brandValue, hasProMode = proMode, hasTelephoto2x = telephoto)
}

/** 根据设备身份决定首启分支（[DeviceProfileCatalog.curatedFor]）。 */
fun DeviceProfileCatalog.branchFor(identity: DeviceIdentity): DeviceSetupBranch =
    curatedFor(identity)?.let { DeviceSetupBranch.Curated(it) } ?: DeviceSetupBranch.Wizard

/** 三问向导草稿（不可变状态机）：依次回答三问后生成 [GenericDeviceAnswers]。 */
data class DeviceSetupDraft(
    val brand: String? = null,
    val hasProMode: Boolean? = null,
    val hasTelephoto2x: Boolean? = null,
) {
    /** 当前待回答的问题；三问完成后为 null（界面展示结果页）。 */
    val currentQuestion: DeviceSetupQuestion?
        get() = when {
            brand == null -> DeviceSetupQuestion.BRAND
            hasProMode == null -> DeviceSetupQuestion.PRO_MODE
            hasTelephoto2x == null -> DeviceSetupQuestion.TELEPHOTO_2X
            else -> null
        }

    /** 已回答的题数（0–3）。 */
    val answeredCount: Int
        get() = listOf(brand, hasProMode, hasTelephoto2x).count { it != null }

    val isComplete: Boolean get() = currentQuestion == null

    fun answerBrand(value: String): DeviceSetupDraft = copy(brand = value)

    fun answerProMode(value: Boolean): DeviceSetupDraft = copy(hasProMode = value)

    fun answerTelephoto2x(value: Boolean): DeviceSetupDraft = copy(hasTelephoto2x = value)

    /** 返回上一题：清掉最后回答的一项；未回答时原样返回。 */
    fun back(): DeviceSetupDraft = when {
        hasTelephoto2x != null -> copy(hasTelephoto2x = null)
        hasProMode != null -> copy(hasProMode = null)
        brand != null -> copy(brand = null)
        else -> this
    }

    /** 三问全部回答后返回答案；未完成时返回 null。 */
    fun toAnswers(): GenericDeviceAnswers? {
        val brandValue = brand ?: return null
        val proMode = hasProMode ?: return null
        val telephoto = hasTelephoto2x ?: return null
        return GenericDeviceAnswers(brand = brandValue, hasProMode = proMode, hasTelephoto2x = telephoto)
    }

    companion object {
        /** 重跑向导时用上一次的通用档案答案预填；精编档案不预填。 */
        fun fromRecord(record: DeviceSetupRecord?): DeviceSetupDraft {
            if (record == null || record.profileId != DeviceProfile.GENERIC_ID) return DeviceSetupDraft()
            return DeviceSetupDraft(
                brand = record.brand,
                hasProMode = record.hasProMode,
                hasTelephoto2x = record.hasTelephoto2x,
            )
        }
    }
}
