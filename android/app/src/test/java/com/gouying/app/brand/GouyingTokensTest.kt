package com.gouying.app.brand

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * 设计令牌单测（tasks 2.2；依据 design.md 决策 10 与 brand-design-system 规格）。
 */
class GouyingTokensTest {

    // ── 色彩 ────────────────────────────────────────────────────────────────

    @Test
    fun colorsMatchDesignDecision10() {
        assertEquals(Color(0xFF0E1014), GouyingColors.Ink)
        assertEquals(Color(0xFF171A21), GouyingColors.Surface)
        assertEquals(Color(0xFF20242E), GouyingColors.SurfaceRaised)
        assertEquals(Color(0xFFF5F0E6), GouyingColors.Paper)
        assertEquals(Color(0xFF9AA1AF), GouyingColors.Muted)
        assertEquals(Color(0xFFFFB454), GouyingColors.Light)
        assertEquals(Color(0xFFF28C28), GouyingColors.LightDeep)
        assertEquals(Color(0xFF58C4C0), GouyingColors.Guide)
        assertEquals(Color(0xFFFF6B5E), GouyingColors.Warn)
        assertEquals(Color(0xFF6FCF97), GouyingColors.Ok)
        assertEquals(Color(0xFF2A2F3A), GouyingColors.Line)
        assertEquals(listOf(GouyingColors.Light, GouyingColors.LightDeep), GouyingColors.LightGradient)
    }

    @Test
    fun textColorPairsMeetWcagAaContrast() {
        val pairs = listOf(
            "paper on ink" to (GouyingColors.Paper to GouyingColors.Ink),
            "paper on surface" to (GouyingColors.Paper to GouyingColors.Surface),
            "paper on surfaceRaised" to (GouyingColors.Paper to GouyingColors.SurfaceRaised),
            "muted on ink" to (GouyingColors.Muted to GouyingColors.Ink),
            "muted on surface" to (GouyingColors.Muted to GouyingColors.Surface),
            "muted on surfaceRaised" to (GouyingColors.Muted to GouyingColors.SurfaceRaised),
            "ink on light" to (GouyingColors.Ink to GouyingColors.Light),
            "ink on lightDeep" to (GouyingColors.Ink to GouyingColors.LightDeep),
            "ink on guide" to (GouyingColors.Ink to GouyingColors.Guide),
            "ink on ok" to (GouyingColors.Ink to GouyingColors.Ok),
            "ink on warn" to (GouyingColors.Ink to GouyingColors.Warn),
            "light on ink" to (GouyingColors.Light to GouyingColors.Ink),
            "light on surface" to (GouyingColors.Light to GouyingColors.Surface),
            "guide on ink" to (GouyingColors.Guide to GouyingColors.Ink),
            "guide on surface" to (GouyingColors.Guide to GouyingColors.Surface),
            "guide on surfaceRaised" to (GouyingColors.Guide to GouyingColors.SurfaceRaised),
            "ok on ink" to (GouyingColors.Ok to GouyingColors.Ink),
            "ok on surface" to (GouyingColors.Ok to GouyingColors.Surface),
            "warn on surface" to (GouyingColors.Warn to GouyingColors.Surface),
            "warn on surfaceRaised" to (GouyingColors.Warn to GouyingColors.SurfaceRaised),
        )
        pairs.forEach { (name, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("$name 对比度 ${"%.2f".format(ratio)}:1 低于 4.5:1", ratio >= 4.5)
        }
    }

    @Test
    fun darkColorSchemeUsesBrandTokens() {
        val scheme = GouyingDarkColorScheme
        assertEquals(GouyingColors.Ink, scheme.background)
        assertEquals(GouyingColors.Paper, scheme.onBackground)
        assertEquals(GouyingColors.Surface, scheme.surface)
        assertEquals(GouyingColors.Paper, scheme.onSurface)
        assertEquals(GouyingColors.SurfaceRaised, scheme.surfaceVariant)
        assertEquals(GouyingColors.Muted, scheme.onSurfaceVariant)
        assertEquals(GouyingColors.Light, scheme.primary)
        assertEquals(GouyingColors.Ink, scheme.onPrimary)
        assertEquals(GouyingColors.Guide, scheme.secondary)
        assertEquals(GouyingColors.Ink, scheme.onSecondary)
        assertEquals(GouyingColors.Warn, scheme.error)
        assertEquals(GouyingColors.Ink, scheme.onError)
        assertEquals(GouyingColors.Line, scheme.outline)
    }

    // ── 字号阶梯 ────────────────────────────────────────────────────────────

    @Test
    fun typographyMatchesFontSizeLadder() {
        assertEquals(40, GouyingFontSizes.DisplayLarge)
        assertEquals(36, GouyingFontSizes.DisplayMedium)
        assertEquals(32, GouyingFontSizes.DisplaySmall)
        assertEquals(26, GouyingFontSizes.HeadlineLarge)
        assertEquals(24, GouyingFontSizes.HeadlineMedium)
        assertEquals(22, GouyingFontSizes.HeadlineSmall)
        assertEquals(16, GouyingFontSizes.BodyLarge)
        assertEquals(15, GouyingFontSizes.BodyMedium)
        assertEquals(13, GouyingFontSizes.BodySmall)
        assertEquals(12, GouyingFontSizes.LabelSmall)

        val allowedRanges = listOf(
            32f..40f, // 展示
            22f..26f, // 标题
            15f..16f, // 正文
            12f..13f, // 辅助
        )
        allTextStyles().forEach { (name, style) ->
            val size = style.fontSize
            assertTrue("$name 必须使用 sp 以跟随系统字体缩放", size.isSp)
            assertTrue(
                "$name 字号 ${size.value}sp 不在规范阶梯 32–40 / 22–26 / 15–16 / 12–13 内",
                allowedRanges.any { size.value in it },
            )
        }
    }

    // ── 间距 / 圆角 / 动效 / 触控 ────────────────────────────────────────────

    @Test
    fun spacingFollowsScale() {
        assertEquals(listOf(4.dp, 8.dp, 12.dp, 16.dp, 24.dp, 32.dp), GouyingSpacing.Scale)
        assertEquals(4.dp, GouyingSpacing.Xs)
        assertEquals(8.dp, GouyingSpacing.Sm)
        assertEquals(12.dp, GouyingSpacing.Md)
        assertEquals(16.dp, GouyingSpacing.Lg)
        assertEquals(24.dp, GouyingSpacing.Xl)
        assertEquals(32.dp, GouyingSpacing.Xxl)
    }

    @Test
    fun radiusMatchesSpec() {
        assertEquals(20.dp, GouyingRadius.Card)
        assertEquals(999.dp, GouyingRadius.Pill)
        assertEquals(16.dp, GouyingRadius.Button)
        assertEquals(14.dp, GouyingRadius.GuideHint)
    }

    @Test
    fun motionNeverExceeds200Ms() {
        assertTrue(GouyingMotion.FastMs in 1..200)
        assertTrue(GouyingMotion.StandardMs in 1..200)
        assertTrue(GouyingMotion.SlowMs in 1..200)
        assertEquals(200, GouyingMotion.MaxDurationMs)
        assertTrue(GouyingMotion.FastMs <= GouyingMotion.StandardMs)
        assertTrue(GouyingMotion.StandardMs <= GouyingMotion.SlowMs)
        assertTrue(GouyingMotion.SlowMs <= GouyingMotion.MaxDurationMs)
    }

    @Test
    fun touchTargetMeets44DpMinimum() {
        assertTrue(GouyingSizes.MinTouchTarget >= 44.dp)
        assertEquals(48.dp, GouyingSizes.MinTouchTarget)
    }

    // ── 工具 ────────────────────────────────────────────────────────────────

    private fun allTextStyles(): List<Pair<String, TextStyle>> = listOf(
        "displayLarge" to GouyingTypography.displayLarge,
        "displayMedium" to GouyingTypography.displayMedium,
        "displaySmall" to GouyingTypography.displaySmall,
        "headlineLarge" to GouyingTypography.headlineLarge,
        "headlineMedium" to GouyingTypography.headlineMedium,
        "headlineSmall" to GouyingTypography.headlineSmall,
        "titleLarge" to GouyingTypography.titleLarge,
        "titleMedium" to GouyingTypography.titleMedium,
        "titleSmall" to GouyingTypography.titleSmall,
        "bodyLarge" to GouyingTypography.bodyLarge,
        "bodyMedium" to GouyingTypography.bodyMedium,
        "bodySmall" to GouyingTypography.bodySmall,
        "labelLarge" to GouyingTypography.labelLarge,
        "labelMedium" to GouyingTypography.labelMedium,
        "labelSmall" to GouyingTypography.labelSmall,
    )

    private fun contrastRatio(first: Color, second: Color): Double {
        val lighter = max(luminance(first), luminance(second))
        val darker = min(luminance(first), luminance(second))
        return (lighter + 0.05) / (darker + 0.05)
    }

    /** WCAG 2.x 相对亮度（sRGB）。 */
    private fun luminance(color: Color): Double {
        fun linear(channel: Float): Double {
            val value = channel.toDouble()
            return if (value <= 0.03928) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
    }
}
