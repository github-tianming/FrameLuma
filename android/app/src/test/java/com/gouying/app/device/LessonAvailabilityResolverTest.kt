package com.gouying.app.device

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 课时适配层（tasks 3.5）：按 ResolvedCapabilities 决定可见性与降级文案；
 * 不支持项不可标记完成但可阅读（DEGRADED_READ_ONLY）或直接不提供（NOT_PROVIDED）。
 */
class LessonAvailabilityResolverTest {

    private val resolver = LessonAvailabilityResolver()
    private val capabilityResolver = DeviceCapabilityResolver()

    private fun onePlusFull(): ResolvedCapabilities =
        capabilityResolver.resolve(DeviceTestFixtures.onePlusProfile, DeviceTestFixtures.fullOnePlusProbe(), null)

    @Test
    fun onePlus11FullCapabilitiesMakeAllDeviceLessonsAvailable() {
        val lessons = resolver.resolveAll(onePlusFull())
        assertTrue(lessons.isNotEmpty())
        lessons.forEach { lesson ->
            assertEquals("${lesson.lessonId} 应完整可用", LessonVisibility.FULL, lesson.visibility)
            assertTrue("${lesson.lessonId} 应可完成", lesson.canComplete)
            assertNull(lesson.notice)
            assertNull(lesson.alternative)
            assertTrue(lesson.missing.isEmpty())
        }
        val longExposure = lessons.first { it.lessonId == "L2-05" }
        assertEquals("长曝光（车水马龙 / 行云流水 / 光绘）", longExposure.title)
        assertEquals(LessonVisibility.FULL, longExposure.visibility)
    }

    @Test
    fun genericWithoutLongExposureMarksL2_05ReadableButNotCompletable() {
        val answers = GenericDeviceAnswers("其他品牌", hasProMode = false, hasTelephoto2x = false)
        val failed = CameraProbeSnapshot.failed("未探测：相机服务不可用")
        val capabilities = capabilityResolver.resolve(genericProfile(answers), failed, answers)
        val lesson = resolver.resolve(LessonRequirementCatalog.find("L2-05")!!, capabilities)

        assertEquals(LessonVisibility.DEGRADED_READ_ONLY, lesson.visibility)
        assertFalse("缺模式的课时不可标记完成", lesson.canComplete)
        assertEquals("你的机型暂无此模式，可看原理与替代方案", lesson.notice)
        assertEquals(
            "用构影内置相机的专业模式，把快门调到 1/2 秒或更长，配合三脚架或固定支撑",
            lesson.alternative,
        )
        assertEquals(setOf(LessonCapability.LONG_EXPOSURE), lesson.missing)
    }

    @Test
    fun genericWithoutManualExposureMarksManualLessonsNotProvided() {
        val answers = GenericDeviceAnswers("其他品牌", hasProMode = false, hasTelephoto2x = false)
        val capabilities = capabilityResolver.resolve(
            genericProfile(answers),
            CameraProbeSnapshot.failed("未探测：相机被占用"),
            answers,
        )
        val lessons = resolver.resolveAll(capabilities).associateBy { it.lessonId }

        listOf("L1-02", "L1-03", "L1-04", "L1-05", "L1-06").forEach { id ->
            val lesson = lessons.getValue(id)
            assertEquals("$id 无手动参数时不提供", LessonVisibility.NOT_PROVIDED, lesson.visibility)
            assertFalse(lesson.canComplete)
            assertEquals("本机不支持手动参数", lesson.notice)
            assertNull("NOT_PROVIDED 不展示替代方案（只保留构图辅助线与模式图鉴通用版）", lesson.alternative)
            assertTrue(LessonCapability.MANUAL_EXPOSURE in lesson.missing)
        }

        // 特色模式课可看原理与替代方案（不可完成）
        assertEquals(LessonVisibility.DEGRADED_READ_ONLY, lessons.getValue("L2-05").visibility)
        assertEquals("你的机型暂无此模式，可看原理与替代方案", lessons.getValue("L2-05").notice)
        assertFalse(lessons.getValue("L2-05").canComplete)
        assertFalse(lessons.getValue("L2-06").canComplete)
    }

    @Test
    fun genericWithoutUltraWideGetsFocalLessonFallbackTip() {
        val probe = DeviceTestFixtures.snapshot(
            DeviceTestFixtures.probedCamera(cameraId = "0", equivalentFocalLengthsMm = listOf(24f)),
            DeviceTestFixtures.probedCamera(cameraId = "1", equivalentFocalLengthsMm = listOf(47f)),
        )
        val answers = GenericDeviceAnswers("小米", hasProMode = true, hasTelephoto2x = true)
        val capabilities = capabilityResolver.resolve(genericProfile(answers), probe, answers)
        assertFalse(capabilities.hasUltraWide)
        assertTrue(capabilities.hasTelephoto2x)

        val focalLesson = resolver.resolve(LessonRequirementCatalog.find("L1-01")!!, capabilities)
        assertEquals(LessonVisibility.DEGRADED_READ_ONLY, focalLesson.visibility)
        assertFalse(focalLesson.canComplete)
        assertEquals("你的机型暂无此模式，可看原理与替代方案", focalLesson.notice)
        assertEquals("三分屏焦距实验只提供 1x 与 2x（或数码变焦）方案；数码变焦是裁切，画质会下降", focalLesson.alternative)
        assertEquals(setOf(LessonCapability.ULTRA_WIDE), focalLesson.missing)
    }

    @Test
    fun genericWithManualProbeButNoRawGetsReadOnlyRawLesson() {
        val answers = GenericDeviceAnswers("小米", hasProMode = true, hasTelephoto2x = false)
        val capabilities = capabilityResolver.resolve(genericProfile(answers), DeviceTestFixtures.genericNoRawProbe(), answers)
        val rawLesson = resolver.resolve(LessonRequirementCatalog.find("L1-09")!!, capabilities)
        assertEquals(LessonVisibility.DEGRADED_READ_ONLY, rawLesson.visibility)
        assertFalse(rawLesson.canComplete)
        assertEquals(setOf(LessonCapability.RAW), rawLesson.missing)
        assertTrue(rawLesson.alternative!!.contains("JPG"))

        // 手动参数课时完整可用（探测到 MANUAL_SENSOR）
        val iso = resolver.resolve(LessonRequirementCatalog.find("L1-02")!!, capabilities)
        assertEquals(LessonVisibility.FULL, iso.visibility)
        assertTrue(iso.canComplete)
    }

    @Test
    fun universalLessonsHaveNoDeviceRequirement() {
        assertNull("L1-08 辅助线与构图不依赖设备能力", LessonRequirementCatalog.find("L1-08"))
        assertNull("L2-12 场景决策助手不依赖设备能力", LessonRequirementCatalog.find("L2-12"))
        assertNull("L2-13 同场对比实验不依赖设备能力", LessonRequirementCatalog.find("L2-13"))
        val all = LessonRequirementCatalog.all()
        assertEquals(all.size, all.map { it.lessonId }.toSet().size)
        all.forEach { requirement ->
            assertNotNull(requirement.title)
            assertTrue("受设备能力影响的课时必须声明至少一项能力", requirement.required.isNotEmpty())
        }
    }
}
