package com.gouying.app.brand.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 品牌组件纯逻辑单测（tasks 2.3）。
 * 组件渲染与交互在 androidTest 的 BrandComponentsTest 中验证。
 */
class BrandComponentsLogicTest {

    // ── HintChip ────────────────────────────────────────────────────────────

    @Test
    fun clampHintText_keepsShortTextUnchanged() {
        assertEquals("后退半步", clampHintText("后退半步"))
        assertEquals("", clampHintText(""))
        assertEquals("", clampHintText("   "))
    }

    @Test
    fun clampHintText_collapsesWhitespaceAndNewlines() {
        assertEquals("往右移 让主体落在三分点", clampHintText("往右移\n  让主体落在三分点"))
        assertEquals("A B", clampHintText("  A\tB  "))
    }

    @Test
    fun clampHintText_truncatesTo14CharactersIncludingEllipsis() {
        val fourteen = "一二三四五六七八九十一二三四"
        assertEquals(14, fourteen.length)
        assertEquals(fourteen, clampHintText(fourteen))

        val fifteen = "一二三四五六七八九十一二三四五"
        val clamped = clampHintText(fifteen)
        assertEquals(14, clamped.length)
        assertTrue(clamped.endsWith("…"))
        assertEquals("一二三四五六七八九十一二三…", clamped)
        assertTrue(clamped.length <= HINT_MAX_CHARS)
    }

    // ── ReadyRing ───────────────────────────────────────────────────────────

    @Test
    fun readyRing_thresholdIs80() {
        assertEquals(80, READY_THRESHOLD)
        assertFalse(isReady(0))
        assertFalse(isReady(79))
        assertTrue(isReady(80))
        assertTrue(isReady(100))
    }

    @Test
    fun readyRing_clampsScoreTo0Through100() {
        assertEquals(0, clampReadiness(-10))
        assertEquals(100, clampReadiness(999))
        assertEquals(86, clampReadiness(86))
        assertTrue(isReady(999))
        assertFalse(isReady(-1))
    }

    @Test
    fun readyRing_labels() {
        assertEquals("再调整一下", readyLabel(79))
        assertEquals("可以拍", readyLabel(80))
        assertEquals("可以拍", readyLabel(86))
        assertEquals("可以拍", readyLabel(120))
        assertEquals("再调整一下", readyLabel(-5))
    }

    // ── ParamSlider ─────────────────────────────────────────────────────────

    @Test
    fun paramSlider_stepCountMapsToMaterialSteps() {
        assertEquals(0, sliderStepsFor(0))
        assertEquals(0, sliderStepsFor(1))
        assertEquals(0, sliderStepsFor(2))
        assertEquals(1, sliderStepsFor(3))
        assertEquals(3, sliderStepsFor(5))
    }

    @Test
    fun paramSlider_stepIndexForValue() {
        assertEquals(0, stepIndexFor(0f, 0f..1f, 3))
        assertEquals(1, stepIndexFor(0.5f, 0f..1f, 3))
        assertEquals(2, stepIndexFor(1f, 0f..1f, 3))
        // 超出范围收敛到端点
        assertEquals(0, stepIndexFor(-2f, 0f..1f, 3))
        assertEquals(2, stepIndexFor(9f, 0f..1f, 3))
        // 单步 / 零跨度不崩溃
        assertEquals(0, stepIndexFor(0.5f, 0f..1f, 1))
        assertEquals(0, stepIndexFor(0.5f, 1f..1f, 5))
    }

    @Test
    fun lockedParam_displayText() {
        assertEquals("快门 1/125 · 锁定", LockedParam("快门", "1/125").displayText)
    }

    // ── SplitPaneTriple ─────────────────────────────────────────────────────

    @Test
    fun splitPane_labelsAndCountAreFixed() {
        assertEquals(3, SPLIT_PANE_COUNT)
        assertEquals("模拟", SplitPaneBadge.Simulated.label)
        assertEquals("实时", SplitPaneBadge.Live.label)
        assertEquals("三列", SplitPaneLayout.Columns.label)
        assertEquals("三行", SplitPaneLayout.Rows.label)
        assertTrue(SPLIT_PANE_SIMULATED_FOOTNOTE.contains("模拟为近似效果"))
    }

    // ── CritiqueCard ────────────────────────────────────────────────────────

    @Test
    fun critiqueGrade_boundaries() {
        assertEquals("优秀", critiqueGrade(80))
        assertEquals("优秀", critiqueGrade(100))
        assertEquals("良好", critiqueGrade(79))
        assertEquals("良好", critiqueGrade(70))
        assertEquals("及格", critiqueGrade(69))
        assertEquals("及格", critiqueGrade(60))
        assertEquals("待提升", critiqueGrade(59))
        assertEquals("待提升", critiqueGrade(-5))
        assertEquals("优秀", critiqueGrade(120))
    }

    @Test
    fun critiqueDimensions_alwaysSixInCanonicalOrder() {
        val normalized = normalizeCritiqueDimensions(
            listOf(
                CritiqueDimension("光线", 80),
                CritiqueDimension("构图", 130),
                CritiqueDimension("不存在的维度", 99),
            ),
        )
        assertEquals(CRITIQUE_DIMENSIONS, normalized.map { it.name })
        assertEquals(6, normalized.size)
        assertEquals(100, normalized.first { it.name == "构图" }.score)
        assertEquals(80, normalized.first { it.name == "光线" }.score)
        // 缺失维度标为「需云端 AI 或人工判断」，不编造分数
        val missing = normalized.filter { it.name !in setOf("构图", "光线") }
        assertEquals(4, missing.size)
        missing.forEach { dimension ->
            assertNull(dimension.score)
            assertEquals(CRITIQUE_NEEDS_CLOUD_OR_HUMAN, dimension.note)
        }
    }

    @Test
    fun critiqueDimensions_nullScoreUsesNoteOrDefault() {
        val normalized = normalizeCritiqueDimensions(
            listOf(
                CritiqueDimension("构图", null),
                CritiqueDimension("后期", null, note = "离线无法判断后期，请上传云端或人工复核"),
            ),
        )
        val composition = normalized.first { it.name == "构图" }
        assertNull(composition.score)
        assertEquals(CRITIQUE_NEEDS_CLOUD_OR_HUMAN, composition.note)

        val post = normalized.first { it.name == "后期" }
        assertNull(post.score)
        assertEquals("离线无法判断后期，请上传云端或人工复核", post.note)
    }

    // ── SelfCheckCard ───────────────────────────────────────────────────────

    @Test
    fun selfCheck_optionsMatchSpecWording() {
        assertEquals(
            listOf("找到了", "没找到", "和我的不一样"),
            SelfCheckOption.entries.map { it.label },
        )
        assertEquals(
            listOf("found", "not_found", "different"),
            SelfCheckOption.entries.map { it.testTagKey },
        )
    }

    @Test
    fun selfCheck_skipOnlyForNotFoundOrDifferent() {
        assertNull(selfCheckNote(null))
        assertNull(selfCheckNote(SelfCheckOption.Found))
        assertEquals(SELF_CHECK_SKIP_NOTE, selfCheckNote(SelfCheckOption.NotFound))
        assertEquals(SELF_CHECK_SKIP_NOTE, selfCheckNote(SelfCheckOption.Different))

        assertFalse(isSelfCheckSkippable(null))
        assertFalse(isSelfCheckSkippable(SelfCheckOption.Found))
        assertTrue(isSelfCheckSkippable(SelfCheckOption.NotFound))
        assertTrue(isSelfCheckSkippable(SelfCheckOption.Different))
    }
}
