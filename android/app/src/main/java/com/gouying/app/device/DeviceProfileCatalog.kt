package com.gouying.app.device

/**
 * 设备影像档案目录（tasks 3.2）。
 *
 * 按 [DeviceIdentity] 的 `Build.MODEL`（PHB110 / CPH2447 / CPH2449 / CPH2451）或
 * `Build.DEVICE`（国行 PHB110 实测为 OP591BL1）匹配一加 11 精编档案；
 * 未命中时返回 [genericProfile] 通用档案。
 *
 * 加载失败（assets 损坏等）不崩溃：记录 [loadFailure] 并全部回退到通用档案。
 */
class DeviceProfileCatalog(
    private val curatedProfiles: List<DeviceProfile>,
    /** 精编档案加载失败原因；正常为 null。 */
    val loadFailure: String? = null,
) : DeviceProfileProvider {

    val curatedProfilesSnapshot: List<DeviceProfile>
        get() = curatedProfiles

    /** 命中精编档案时返回它，否则返回 null（调用方走通用档案 / 三问向导）。 */
    fun curatedFor(identity: DeviceIdentity): DeviceProfile? =
        curatedProfiles.firstOrNull { it.matches(identity) }

    override fun profileFor(identity: DeviceIdentity, answers: GenericDeviceAnswers?): DeviceProfile =
        curatedFor(identity) ?: genericProfile(answers)

    companion object {
        /** 精编档案在 assets 下的路径（相对 `assets/`）。 */
        const val PROFILE_ASSET_PATH: String = "content/oneplus11.json"

        /** 解析 JSON 文本构建目录；JSON 损坏或缺字段时抛出异常。 */
        fun fromJson(json: String): DeviceProfileCatalog =
            DeviceProfileCatalog(listOf(DeviceProfileJson.parse(json)))

        /** 从 assets 读取精编档案；任何读取 / 解析失败都回退为空目录（全部机型走通用档案）。 */
        fun fromAssets(readAsset: (String) -> String): DeviceProfileCatalog = try {
            fromJson(readAsset(PROFILE_ASSET_PATH))
        } catch (error: Exception) {
            DeviceProfileCatalog(emptyList(), loadFailure = error.message ?: error.javaClass.simpleName)
        }

        fun empty(): DeviceProfileCatalog = DeviceProfileCatalog(emptyList())
    }
}
