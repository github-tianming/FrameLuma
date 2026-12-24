package com.gouying.app.device

import java.io.File

/** 设备能力测试夹具：真实 oneplus11.json 与可复用的假探测结果。 */
internal object DeviceTestFixtures {

    val bundledProfileJson: String by lazy {
        listOf(
            File("src/main/assets/content/oneplus11.json"),
            File("app/src/main/assets/content/oneplus11.json"),
        ).firstOrNull { it.isFile }?.readText(Charsets.UTF_8)
            ?: error("找不到 oneplus11.json")
    }

    val onePlusProfile: DeviceProfile by lazy { DeviceProfileJson.parse(bundledProfileJson) }

    val onePlusCatalog: DeviceProfileCatalog by lazy { DeviceProfileCatalog.fromJson(bundledProfileJson) }

    val onePlusIdentity: DeviceIdentity = DeviceIdentity("OnePlus", "OnePlus", "PHB110", "OP591BL1")

    val xiaomiIdentity: DeviceIdentity = DeviceIdentity("Xiaomi", "Xiaomi", "23127PN0CC", "fuxi")

    fun probedCamera(
        cameraId: String = "0",
        isoRange: IntRange? = 100..6400,
        exposureTimeRangeNs: LongRange? = 100_000L..100_000_000L,
        evRange: ClosedFloatingPointRange<Float>? = -2f..2f,
        evStep: Float? = 0.5f,
        awbModes: Set<AwbMode> = setOf(AwbMode.AUTO, AwbMode.DAYLIGHT),
        focalLengthsMm: List<Float> = listOf(5.7f),
        apertures: List<Float> = listOf(1.8f),
        maxDigitalZoom: Float? = 10f,
        supportsManualSensor: Boolean = true,
        supportsManualPostProcessing: Boolean = true,
        supportsRaw: Boolean = false,
        supportsHighSpeedVideo: Boolean = false,
        flashAvailable: Boolean = true,
        sensorSizeMm: SensorSizeMm? = SensorSizeMm(8f, 6f),
        equivalentFocalLengthsMm: List<Float> = listOf(24f),
        warnings: List<String> = emptyList(),
    ): ProbedCamera = ProbedCamera(
        cameraId = cameraId,
        isoRange = isoRange,
        exposureTimeRangeNs = exposureTimeRangeNs,
        evRange = evRange,
        evStep = evStep,
        awbModes = awbModes,
        focalLengthsMm = focalLengthsMm,
        apertures = apertures,
        maxDigitalZoom = maxDigitalZoom,
        supportsManualSensor = supportsManualSensor,
        supportsManualPostProcessing = supportsManualPostProcessing,
        supportsRaw = supportsRaw,
        supportsHighSpeedVideo = supportsHighSpeedVideo,
        flashAvailable = flashAvailable,
        sensorSizeMm = sensorSizeMm,
        equivalentFocalLengthsMm = equivalentFocalLengthsMm,
        warnings = warnings,
    )

    fun snapshot(vararg cameras: ProbedCamera): CameraProbeSnapshot =
        CameraProbeSnapshot.probed(cameras.toList())

    /** 一加 11 完整探测（支持手动 / RAW / 长曝光 / 闪光灯）。 */
    fun fullOnePlusProbe(): CameraProbeSnapshot = snapshot(
        probedCamera(
            isoRange = 100..6400,
            exposureTimeRangeNs = 100_000L..1_000_000_000L,
            supportsRaw = true,
            supportsHighSpeedVideo = true,
            maxDigitalZoom = 10f,
        ),
    )

    /** 通用机型探测：有手动参数但无 RAW、无长曝光、无高速视频、只有一颗主摄。 */
    fun genericNoRawProbe(): CameraProbeSnapshot = snapshot(
        probedCamera(
            isoRange = 100..3200,
            exposureTimeRangeNs = 100_000L..100_000_000L,
            supportsRaw = false,
            supportsHighSpeedVideo = false,
        ),
    )
}
