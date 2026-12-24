package com.gouying.app.brand

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * 构影色彩令牌（tasks 2.2；依据 design.md 决策 10 与 brand-design-system 规格）。
 *
 * 语义约定：
 * - [Light] / [LightDeep]：学习、重点、主光方向示意（琥珀）；
 * - [Guide]：AI 指导、构图箭头、提示胶囊、可拍准备度环、可交互图标（青）；
 * - [Warn]：过曝、错误、危险；[Ok]：对齐、通过；
 * - [Guide] 与 [Light] 不混用（见 spec「指导青只用于指导元素」）。
 */
object GouyingColors {
    /** 主背景 / 应用图标底 */
    val Ink: Color = Color(0xFF0E1014)

    /** 卡片 / 面板 */
    val Surface: Color = Color(0xFF171A21)

    /** 抬升层 / 次级面板 */
    val SurfaceRaised: Color = Color(0xFF20242E)

    /** 主文字 */
    val Paper: Color = Color(0xFFF5F0E6)

    /** 次要文字 */
    val Muted: Color = Color(0xFF9AA1AF)

    /** 光 / 学习 / 重点 / 主光示意（渐变起点） */
    val Light: Color = Color(0xFFFFB454)

    /** 光 / 学习 / 重点 / 主光示意（渐变终点） */
    val LightDeep: Color = Color(0xFFF28C28)

    /** AI 指导 / 构图箭头 / 可交互 */
    val Guide: Color = Color(0xFF58C4C0)

    /** 过曝、错误、危险 */
    val Warn: Color = Color(0xFFFF6B5E)

    /** 对齐 / 通过 */
    val Ok: Color = Color(0xFF6FCF97)

    /** 分隔线 / 描边 */
    val Line: Color = Color(0xFF2A2F3A)

    // ── 派生令牌（半透明，用于取景层深色半透明底；不含大面积实色块）──────────────

    /** 取景层提示底：80% 墨黑 */
    val Scrim: Color = Color(0xCC0E1014)

    /** 取景层更强的遮罩：90% 墨黑 */
    val ScrimStrong: Color = Color(0xE60E1014)

    /** 主光 / 重点文字的线性渐变 [Light] → [LightDeep] */
    val LightGradient: List<Color> = listOf(Light, LightDeep)

    /** 便捷拿到主光渐变画刷（每次返回新实例，避免跨 Composable 共享可变画刷） */
    fun lightBrush(): Brush = Brush.linearGradient(LightGradient)
}
