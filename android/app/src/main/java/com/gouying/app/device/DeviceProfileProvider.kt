package com.gouying.app.device

/**
 * 设备影像档案提供者（tasks 3.2；原占位接口 tasks 1.2）。
 *
 * 职责：按设备身份返回「一加 11 精编档案」或「通用档案」；
 * 与运行时探测结果的合并由 [DeviceCapabilityResolver] 完成
 * （数值范围以探测为准，叙事与模式清单以档案为准）。
 */
interface DeviceProfileProvider {
    /**
     * @param identity 设备身份（Build.MANUFACTURER / BRAND / MODEL / DEVICE）
     * @param answers 通用机型的三问向导答案；精编机型忽略
     */
    fun profileFor(identity: DeviceIdentity, answers: GenericDeviceAnswers? = null): DeviceProfile
}
