package com.gouying.app.device

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import kotlin.math.hypot
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 运行时相机能力探测（tasks 3.3；design.md 决策 3「运行时探测」）。
 *
 * 分两层：
 * 1. 纯 Kotlin 的 [CameraProbeMapper]：把 [RawCameraCharacteristics]（JVM 单测可直接伪造）
 *    映射为 [ProbedCamera]（有效区间、EV 范围、等效焦距），非法 / 缺失字段降级为 null 并记 warning。
 * 2. [AndroidCameraCapabilityProbe]：读取全部后置摄像头的 Camera2 `CameraCharacteristics`，
 *    在 IO 线程执行；任何失败（无相机服务 / 相机被占用 / 无权限）都返回 [ProbeStatus.FAILED] 并标「未探测」，
 *    由 [DeviceCapabilityResolver] 回退到档案并提示用户。
 *
 * 数值范围以探测为准；档案（oneplus11.json）不写任何未核实的 OEM 滑块数值。
 */

/** 自动白平衡模式（Camera2 CONTROL_AWB_MODE_* 的命名映射）。 */
enum class AwbMode {
    AUTO, INCANDESCENT, FLUORESCENT, WARM_FLUORESCENT, DAYLIGHT, CLOUDY_DAYLIGHT, TWILIGHT, SHADE, OFF, OTHER,
}

/** Camera2 REQUEST_AVAILABLE_CAPABILITIES_* 的命名映射。 */
enum class CameraCapability {
    BACKWARD_COMPATIBLE,
    MANUAL_SENSOR,
    MANUAL_POST_PROCESSING,
    RAW,
    PRIVATE_REPROCESSING,
    READ_SENSOR_SETTINGS,
    BURST_CAPTURE,
    YUV_REPROCESSING,
    DEPTH_OUTPUT,
    CONSTRAINED_HIGH_SPEED_VIDEO,
    MOTION_TRACKING,
    LOGICAL_MULTI_CAMERA,
    MONOCHROME,
    SECURE_IMAGE,
    SYSTEM_CAMERA,
    ULTRA_HIGH_RESOLUTION_SENSOR,
    OTHER,
}

enum class ProbeStatus { PROBED, FAILED }

data class SensorSizeMm(val widthMm: Float, val heightMm: Float) {
    /** 有效成像圈对角线（mm）；宽高非法时返回 0。 */
    fun diagonalMm(): Double {
        if (widthMm <= 0f || heightMm <= 0f) return 0.0
        return hypot(widthMm.toDouble(), heightMm.toDouble())
    }
}

/**
 * 相机 Characteristics 的纯 Kotlin 快照（用于把 Android Framework 类型隔离在 [AndroidCameraCapabilityProbe]）。
 * 所有范围可为 null，表示系统未提供该字段。
 */
data class RawCameraCharacteristics(
    val cameraId: String,
    val lensFacingBack: Boolean,
    val isoRange: IntRange?,
    val exposureTimeRangeNs: LongRange?,
    /** CONTROL_AE_COMPENSATION_RANGE 的原始档位（单位：step），配合 [aeCompensationStepEv]。 */
    val aeCompensationRangeSteps: IntRange?,
    /** CONTROL_AE_COMPENSATION_STEP（每档 EV）。 */
    val aeCompensationStepEv: Float?,
    val awbModes: Set<AwbMode>,
    val focalLengthsMm: List<Float>,
    val apertures: List<Float>,
    val maxDigitalZoom: Float?,
    val capabilities: Set<CameraCapability>,
    val flashAvailable: Boolean,
    val sensorSizeMm: SensorSizeMm?,
)

/** 单颗后置摄像头的探测结果（区间已校验，等效焦距已换算）。 */
data class ProbedCamera(
    val cameraId: String,
    val isoRange: IntRange?,
    val exposureTimeRangeNs: LongRange?,
    /** 曝光补偿范围（EV，已乘 step）；系统未提供时为 null。 */
    val evRange: ClosedFloatingPointRange<Float>?,
    val evStep: Float?,
    val awbModes: Set<AwbMode>,
    val focalLengthsMm: List<Float>,
    val apertures: List<Float>,
    val maxDigitalZoom: Float?,
    val supportsManualSensor: Boolean,
    val supportsManualPostProcessing: Boolean,
    val supportsRaw: Boolean,
    val supportsHighSpeedVideo: Boolean,
    val flashAvailable: Boolean,
    val sensorSizeMm: SensorSizeMm?,
    /** 35mm 等效焦距（按 SENSOR_INFO_PHYSICAL_SIZE 的对角线换算）；缺传感器尺寸时为空。 */
    val equivalentFocalLengthsMm: List<Float>,
    /** 字段缺失 / 非法的说明（如「ISO 范围无效」）。 */
    val warnings: List<String>,
)

/** 一次完整探测的结果。 */
data class CameraProbeSnapshot(
    val status: ProbeStatus,
    val cameras: List<ProbedCamera>,
    val failureReason: String? = null,
) {
    val isProbed: Boolean get() = status == ProbeStatus.PROBED

    /** 主后置摄像头（cameraIdList 顺序的第一个后置摄像头）。 */
    val primaryCamera: ProbedCamera? get() = cameras.firstOrNull()

    companion object {
        /** 失败即「未探测」：不伪造任何范围。 */
        fun failed(reason: String): CameraProbeSnapshot =
            CameraProbeSnapshot(status = ProbeStatus.FAILED, cameras = emptyList(), failureReason = reason)

        fun probed(cameras: List<ProbedCamera>): CameraProbeSnapshot =
            CameraProbeSnapshot(status = ProbeStatus.PROBED, cameras = cameras, failureReason = null)
    }
}

/** 相机能力探测入口（真机实现 [AndroidCameraCapabilityProbe]；JVM 测试可用假实现）。 */
interface CameraCapabilityProbe {
    suspend fun probe(): CameraProbeSnapshot
}

/** 无法访问相机服务时使用的兜底实现（JVM 容器 / 测试环境）。 */
object UnavailableCameraCapabilityProbe : CameraCapabilityProbe {
    const val REASON: String = "未探测：当前环境无法访问相机服务"

    override suspend fun probe(): CameraProbeSnapshot = CameraProbeSnapshot.failed(REASON)
}

/** 纯 Kotlin 映射：Characteristics 快照 → 探测结果（tasks 3.3 单测覆盖区间映射）。 */
object CameraProbeMapper {

    /** 35mm 全画幅对角线（36×24mm）。 */
    const val FULL_FRAME_DIAGONAL_MM: Double = 43.2666153

    /** 只保留后置摄像头（保持 cameraIdList 顺序）。 */
    fun mapAll(raws: List<RawCameraCharacteristics>): List<ProbedCamera> =
        raws.filter { it.lensFacingBack }.map(::map)

    fun map(raw: RawCameraCharacteristics): ProbedCamera {
        val warnings = mutableListOf<String>()

        val isoRange = raw.isoRange?.takeIf { it.first > 0 && it.last >= it.first } ?: run {
            if (raw.isoRange != null) warnings += "ISO 范围无效，已忽略"
            null
        }
        val exposureRange = raw.exposureTimeRangeNs?.takeIf { it.first > 0L && it.last >= it.first } ?: run {
            if (raw.exposureTimeRangeNs != null) warnings += "曝光时间范围无效，已忽略"
            null
        }
        val step = raw.aeCompensationStepEv?.takeIf { it > 0f && it.isFinite() } ?: run {
            if (raw.aeCompensationStepEv != null) warnings += "曝光补偿步长无效，已忽略"
            null
        }
        val evRange = if (raw.aeCompensationRangeSteps != null && step != null) {
            if (raw.aeCompensationRangeSteps.first <= raw.aeCompensationRangeSteps.last) {
                raw.aeCompensationRangeSteps.first * step..raw.aeCompensationRangeSteps.last * step
            } else {
                warnings += "曝光补偿范围无效，已忽略"
                null
            }
        } else {
            null
        }

        val focalLengths = raw.focalLengthsMm.filter { it > 0f && it.isFinite() }.sorted()
        val apertures = raw.apertures.filter { it > 0f && it.isFinite() }.sorted()
        val maxDigitalZoom = raw.maxDigitalZoom?.takeIf { it >= 1f && it.isFinite() } ?: run {
            if (raw.maxDigitalZoom != null) warnings += "数码变焦上限无效，已忽略"
            null
        }

        val sensorSize = raw.sensorSizeMm?.takeIf { it.diagonalMm() > 0.0 } ?: run {
            if (raw.sensorSizeMm != null) warnings += "传感器尺寸无效，无法换算等效焦距"
            null
        }
        val equivalentFocal = if (sensorSize != null) {
            val crop = FULL_FRAME_DIAGONAL_MM / sensorSize.diagonalMm()
            focalLengths.map { (it * crop).toFloat() }
        } else {
            emptyList()
        }

        return ProbedCamera(
            cameraId = raw.cameraId,
            isoRange = isoRange,
            exposureTimeRangeNs = exposureRange,
            evRange = evRange,
            evStep = step,
            awbModes = raw.awbModes,
            focalLengthsMm = focalLengths,
            apertures = apertures,
            maxDigitalZoom = maxDigitalZoom,
            supportsManualSensor = CameraCapability.MANUAL_SENSOR in raw.capabilities,
            supportsManualPostProcessing = CameraCapability.MANUAL_POST_PROCESSING in raw.capabilities,
            supportsRaw = CameraCapability.RAW in raw.capabilities,
            supportsHighSpeedVideo = CameraCapability.CONSTRAINED_HIGH_SPEED_VIDEO in raw.capabilities,
            flashAvailable = raw.flashAvailable,
            sensorSizeMm = sensorSize,
            equivalentFocalLengthsMm = equivalentFocal,
            warnings = warnings,
        )
    }
}

/** Android 实现：读取全部后置摄像头的 Camera2 Characteristics（IO 线程；失败返回「未探测」）。 */
class AndroidCameraCapabilityProbe(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : CameraCapabilityProbe {

    private val appContext: Context = context.applicationContext

    override suspend fun probe(): CameraProbeSnapshot = withContext(ioDispatcher) {
        val manager = try {
            appContext.getSystemService(CameraManager::class.java)
        } catch (error: Exception) {
            null
        } ?: return@withContext CameraProbeSnapshot.failed("未探测：本机没有相机服务")

        val ids = try {
            manager.cameraIdList
        } catch (error: CameraAccessException) {
            return@withContext CameraProbeSnapshot.failed("未探测：相机服务不可用（${error.reason}）")
        } catch (error: SecurityException) {
            return@withContext CameraProbeSnapshot.failed("未探测：没有读取相机参数的权限")
        } catch (error: Exception) {
            return@withContext CameraProbeSnapshot.failed("未探测：${error.message ?: error.javaClass.simpleName}")
        }

        val rawCameras = mutableListOf<RawCameraCharacteristics>()
        var firstError: String? = null
        ids.forEach { id ->
            try {
                val characteristics = manager.getCameraCharacteristics(id)
                rawCameras += readRaw(id, characteristics)
            } catch (error: CameraAccessException) {
                if (firstError == null) firstError = "相机服务不可用（${error.reason}）"
            } catch (error: SecurityException) {
                if (firstError == null) firstError = "没有读取相机参数的权限"
            } catch (error: Exception) {
                if (firstError == null) firstError = error.message ?: error.javaClass.simpleName
            }
        }

        val cameras = CameraProbeMapper.mapAll(rawCameras)
        if (cameras.isEmpty()) {
            val detail = firstError?.let { "（$it）" } ?: ""
            CameraProbeSnapshot.failed("未探测：未读取到后置摄像头参数$detail")
        } else {
            CameraProbeSnapshot.probed(cameras)
        }
    }

    private fun readRaw(cameraId: String, characteristics: CameraCharacteristics): RawCameraCharacteristics {
        val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
        val isoRange = characteristics.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
            ?.let { it.lower..it.upper }
        val exposureRange = characteristics.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
            ?.let { it.lower..it.upper }
        val aeRange = characteristics.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_RANGE)
            ?.let { it.lower..it.upper }
        val aeStep = characteristics.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_STEP)?.toFloat()
        val awbModes = characteristics.get(CameraCharacteristics.CONTROL_AWB_AVAILABLE_MODES)
            ?.map { mapAwbMode(it) }
            ?.toSet()
            ?: emptySet()
        val focalLengths = characteristics.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
            ?.toList()
            ?: emptyList()
        val apertures = characteristics.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
            ?.toList()
            ?: emptyList()
        val maxDigitalZoom = characteristics.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM)
        val capabilities = characteristics.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
            ?.map { mapCapability(it) }
            ?.toSet()
            ?: emptySet()
        val flashAvailable = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) ?: false
        val sensorSize = characteristics.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
            ?.let { SensorSizeMm(it.width, it.height) }

        return RawCameraCharacteristics(
            cameraId = cameraId,
            lensFacingBack = facing == CameraCharacteristics.LENS_FACING_BACK,
            isoRange = isoRange,
            exposureTimeRangeNs = exposureRange,
            aeCompensationRangeSteps = aeRange,
            aeCompensationStepEv = aeStep,
            awbModes = awbModes,
            focalLengthsMm = focalLengths,
            apertures = apertures,
            maxDigitalZoom = maxDigitalZoom,
            capabilities = capabilities,
            flashAvailable = flashAvailable,
            sensorSizeMm = sensorSize,
        )
    }

    private fun mapAwbMode(value: Int): AwbMode = when (value) {
        CameraCharacteristics.CONTROL_AWB_MODE_AUTO -> AwbMode.AUTO
        CameraCharacteristics.CONTROL_AWB_MODE_INCANDESCENT -> AwbMode.INCANDESCENT
        CameraCharacteristics.CONTROL_AWB_MODE_FLUORESCENT -> AwbMode.FLUORESCENT
        CameraCharacteristics.CONTROL_AWB_MODE_WARM_FLUORESCENT -> AwbMode.WARM_FLUORESCENT
        CameraCharacteristics.CONTROL_AWB_MODE_DAYLIGHT -> AwbMode.DAYLIGHT
        CameraCharacteristics.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT -> AwbMode.CLOUDY_DAYLIGHT
        CameraCharacteristics.CONTROL_AWB_MODE_TWILIGHT -> AwbMode.TWILIGHT
        CameraCharacteristics.CONTROL_AWB_MODE_SHADE -> AwbMode.SHADE
        CameraCharacteristics.CONTROL_AWB_MODE_OFF -> AwbMode.OFF
        else -> AwbMode.OTHER
    }

    private fun mapCapability(value: Int): CameraCapability = when (value) {
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_BACKWARD_COMPATIBLE -> CameraCapability.BACKWARD_COMPATIBLE
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR -> CameraCapability.MANUAL_SENSOR
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_POST_PROCESSING -> CameraCapability.MANUAL_POST_PROCESSING
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW -> CameraCapability.RAW
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_PRIVATE_REPROCESSING -> CameraCapability.PRIVATE_REPROCESSING
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_READ_SENSOR_SETTINGS -> CameraCapability.READ_SENSOR_SETTINGS
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_BURST_CAPTURE -> CameraCapability.BURST_CAPTURE
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_YUV_REPROCESSING -> CameraCapability.YUV_REPROCESSING
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_DEPTH_OUTPUT -> CameraCapability.DEPTH_OUTPUT
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_CONSTRAINED_HIGH_SPEED_VIDEO -> CameraCapability.CONSTRAINED_HIGH_SPEED_VIDEO
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MOTION_TRACKING -> CameraCapability.MOTION_TRACKING
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA -> CameraCapability.LOGICAL_MULTI_CAMERA
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MONOCHROME -> CameraCapability.MONOCHROME
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_SECURE_IMAGE_DATA -> CameraCapability.SECURE_IMAGE
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_SYSTEM_CAMERA -> CameraCapability.SYSTEM_CAMERA
        CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_ULTRA_HIGH_RESOLUTION_SENSOR -> CameraCapability.ULTRA_HIGH_RESOLUTION_SENSOR
        else -> CameraCapability.OTHER
    }
}
