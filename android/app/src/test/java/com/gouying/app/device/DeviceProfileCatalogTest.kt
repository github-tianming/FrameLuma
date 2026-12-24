package com.gouying.app.device

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 设备档案解析与匹配（tasks 3.1 / 3.2）：
 * - 直接解析真实的 assets/content/oneplus11.json（校验脚本之外的第二道保险）；
 * - 四个型号代号 + 国行 Build.DEVICE（OP591BL1）命中一加 11；未知机型回退通用档案；
 * - 字段完整（三颗镜头的角色 / 等效焦距 / 光圈 / 视场角，视频四项，模式清单，来源）。
 */
class DeviceProfileCatalogTest {

    private val assetJson: String by lazy { readAsset() }

    private fun readAsset(): String {
        val candidates = listOf(
            File("src/main/assets/content/oneplus11.json"),
            File("app/src/main/assets/content/oneplus11.json"),
        )
        val file = candidates.firstOrNull { it.isFile }
            ?: error("找不到 oneplus11.json，尝试过：${candidates.joinToString { it.absolutePath }}")
        return file.readText(Charsets.UTF_8)
    }

    private fun identity(model: String, device: String = model) =
        DeviceIdentity(manufacturer = "OnePlus", brand = "OnePlus", model = model, device = device)

    @Test
    fun parsesBundledOnePlus11ProfileFromAssets() {
        val catalog = DeviceProfileCatalog.fromJson(assetJson)
        assertNull("合法 JSON 不应有 loadFailure", catalog.loadFailure)
        assertEquals(listOf("oneplus11"), catalog.curatedProfilesSnapshot.map { it.id })

        val profile = catalog.curatedFor(identity("PHB110"))
        assertNotNull(profile)
        profile!!
        assertTrue(profile.curated)
        assertEquals("一加 11", profile.marketingName)
        assertEquals("一加 11 · 精编课程已适配", profile.displayName)
        assertEquals(listOf("PHB110", "CPH2447", "CPH2449", "CPH2451"), profile.modelCodes)
        assertEquals(listOf("OP591BL1"), profile.deviceCodes)
        assertTrue(profile.sources.isNotEmpty())
    }

    @Test
    fun matchesAllFourModelCodesAndDeviceCode() {
        val catalog = DeviceProfileCatalog.fromJson(assetJson)
        listOf(
            identity("PHB110"),
            identity("CPH2447"),
            identity("CPH2449"),
            identity("CPH2451"),
            identity("SomeModel", device = "OP591BL1"),
            identity("phb110", device = "op591bl1"), // 忽略大小写
        ).forEach { id ->
            assertEquals("应命中一加 11：$id", "oneplus11", catalog.curatedFor(id)?.id)
        }
    }

    @Test
    fun unknownDeviceFallsBackToGenericProfile() {
        val catalog = DeviceProfileCatalog.fromJson(assetJson)
        val unknown = identity("23127PN0CC", device = "fuxi")
        assertNull(catalog.curatedFor(unknown))

        val generic = catalog.profileFor(unknown, GenericDeviceAnswers("小米", hasProMode = true, hasTelephoto2x = false))
        assertEquals(DeviceProfile.GENERIC_ID, generic.id)
        assertFalse(generic.curated)
        assertEquals("小米", generic.brand)
        assertEquals("小米 · 通用档案", generic.displayName)
        assertEquals("通用课程（由本机探测与自检生成）", generic.tagline)
        assertTrue("通用档案不应含精编镜头", generic.lenses.isEmpty())
        assertTrue(generic.modelCodes.isEmpty())

        val withoutAnswers = catalog.profileFor(unknown, null)
        assertEquals("通用", withoutAnswers.brand)
        assertTrue(withoutAnswers.lenses.isEmpty())
    }

    @Test
    fun onePlus11ProfileFieldsMatchDecisionTable() {
        val profile = DeviceProfileJson.parse(assetJson)

        // 三颗后置镜头：角色名、等效焦距、光圈、视场角、传感器、来源齐全
        assertEquals(3, profile.lenses.size)
        val main = profile.lens(LensRole.MAIN)!!
        assertEquals("主摄", main.roleLabel)
        assertEquals("索尼 IMX890", main.sensor)
        assertEquals(50, main.megapixels)
        assertEquals(1.8, main.aperture, 0.0001)
        assertEquals(24.0, main.focalLengthEquivalentMm!!, 0.0001)
        assertNull(main.focalLengthEquivalentRangeMm)
        assertEquals(84.0, main.fieldOfViewDegrees, 0.0001)
        assertEquals(true, main.hasOis)
        assertTrue(main.hasAutofocus)
        assertEquals("24mm", main.focalLengthLabel)
        assertTrue(main.focalLengthVerified)
        assertEquals("official_specs", main.source.id)

        val ultraWide = profile.lens(LensRole.ULTRA_WIDE)!!
        assertEquals("超广角", ultraWide.roleLabel)
        assertEquals("索尼 IMX581", ultraWide.sensor)
        assertEquals(2.2, ultraWide.aperture, 0.0001)
        assertEquals("官方 115° 视场角", 115.0, ultraWide.fieldOfViewDegrees, 0.0001)
        assertEquals(3.5, ultraWide.macroMinDistanceCm!!, 0.0001)
        assertNull("官方未标注 OIS 时不臆断为 false", ultraWide.hasOis)
        assertFalse("超广角等效焦距为换算参考值，必须标未验证", ultraWide.focalLengthVerified)

        val telephoto = profile.lens(LensRole.TELEPHOTO)!!
        assertEquals("人像长焦", telephoto.roleLabel)
        assertEquals("索尼 IMX709", telephoto.sensor)
        assertEquals("RGBW", telephoto.sensorType)
        assertEquals(2.0, telephoto.opticalZoom, 0.0001)
        assertEquals(ZoomType.OPTICAL, telephoto.zoomType)
        assertNull("长焦等效焦距不写死单一数字", telephoto.focalLengthEquivalentMm)
        assertEquals(46.0..48.0, telephoto.focalLengthEquivalentRangeMm)
        assertEquals("约 46–48mm（2 倍光学变焦）", telephoto.focalLengthLabel)
        assertEquals(49.0, telephoto.fieldOfViewDegrees, 0.0001)

        // 变焦与视频规格
        assertEquals(2.0, profile.zoom!!.opticalZoom, 0.0001)
        assertEquals(20.0, profile.zoom!!.maxDigitalZoom, 0.0001)
        val video = profile.video!!
        assertTrue(video.slowMotion.any { it.resolution == "1080p" && 240 in it.fps })
        assertTrue(video.slowMotion.any { it.resolution == "720p" && 480 in it.fps && 240 in it.fps })
        assertTrue(video.movieMode.any { it.resolution == "4K" && 30 in it.fps })
        assertTrue(video.timeLapse.any { it.resolution == "4K" && 30 in it.fps })
        assertTrue(video.timeLapse.any { it.resolution == "1080p" && 30 in it.fps })
        assertTrue(video.multiView.any { it.resolution == "1080p" && 30 in it.fps })
        assertTrue(video.recording.any { it.resolution == "8K" && 24 in it.fps })
        assertEquals("EIS / OIS", video.stabilization)

        // 模式清单 18 项 + 关键特性
        assertEquals(18, profile.modes.size)
        listOf("夜景", "专业", "慢动作", "电影", "长曝光", "多景录像", "移轴", "XPAN", "自动微距").forEach { label ->
            assertTrue("缺少模式 $label", profile.modes.any { it.label == label })
        }
        assertTrue(profile.hasFeature("raw"))
        assertTrue(profile.hasFeature("high_res"))
        assertTrue(profile.hasFeature("xpan_style"))
        assertTrue(profile.hasFeature("long_exposure"))
        assertTrue(profile.hasFeature("tilt_shift"))
        assertTrue(profile.hasFeature("macro_3_5cm"))

        // 系统与冲突记录
        assertTrue(profile.system!!.launch.contains("ColorOS 13"))
        assertTrue(profile.system!!.maxSupported.contains("ColorOS 16"))
        assertTrue(profile.disputes.any { it.adopted.contains("115") })
        assertTrue(profile.disputes.any { it.adopted.contains("46–48") })

        // 每条事实的来源都在 sources 表中且带 label / url / verified
        val videoSources = profile.video!!.let { v ->
            v.recording.map { it.source } + v.slowMotion.map { it.source } + v.movieMode.map { it.source } +
                v.timeLapse.map { it.source } + v.multiView.map { it.source }
        }
        (profile.lenses.map { it.source } + videoSources +
            listOf(profile.video!!.source, profile.zoom!!.source, profile.system!!.source, profile.chipset!!.source) +
            profile.modes.map { it.source } + profile.features.map { it.source } + profile.disputes.map { it.source })
            .forEach { source ->
                assertTrue(source.label.isNotBlank())
                assertTrue(source.url.startsWith("http"))
                assertEquals(source.id, profile.sources[source.id]?.id)
            }

        // 决策 3：不写未核实的 OEM 滑块数值
        assertNull(profile.referenceRanges)
    }

    @Test
    fun corruptedJsonFallsBackToEmptyCatalogWithoutCrashing() {
        val catalog = DeviceProfileCatalog.fromAssets { "{ not valid json" }
        assertNotNull("应记录加载失败原因", catalog.loadFailure)
        assertTrue(catalog.curatedProfilesSnapshot.isEmpty())
        val profile = catalog.profileFor(identity("PHB110"))
        assertEquals(DeviceProfile.GENERIC_ID, profile.id)
        assertFalse(profile.curated)
    }

    @Test
    fun missingSourceIsRejected() {
        val broken = assetJson.replaceFirst("\"source\": \"official_specs\"", "\"source\": \"not_a_source\"")
        val catalog = DeviceProfileCatalog.fromAssets { broken }
        assertNotNull(catalog.loadFailure)
        assertTrue(catalog.loadFailure!!.contains("not_a_source"))
    }
}
