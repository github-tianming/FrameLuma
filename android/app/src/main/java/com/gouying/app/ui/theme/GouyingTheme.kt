package com.gouying.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 骨架阶段的最小色值，取自 design.md 决策 10；完整品牌令牌与组件在 tasks 2.2 落地后迁移到 brand/。
val GouyingInk: Color = Color(0xFF0E1014)
val GouyingSurface: Color = Color(0xFF171A21)
val GouyingPaper: Color = Color(0xFFF5F0E6)
val GouyingMuted: Color = Color(0xFF9AA1AF)
val GouyingLightStart: Color = Color(0xFFFFB454)
val GouyingLightEnd: Color = Color(0xFFF28C28)
val GouyingGuide: Color = Color(0xFF58C4C0)
val GouyingWarn: Color = Color(0xFFFF6B5E)
val GouyingOk: Color = Color(0xFF6FCF97)

private val GouyingDarkColorScheme = darkColorScheme(
    primary = GouyingLightStart,
    onPrimary = GouyingInk,
    secondary = GouyingGuide,
    onSecondary = GouyingInk,
    background = GouyingInk,
    onBackground = GouyingPaper,
    surface = GouyingSurface,
    onSurface = GouyingPaper,
    surfaceVariant = Color(0xFF262B36),
    onSurfaceVariant = GouyingMuted,
    error = GouyingWarn,
    onError = GouyingInk,
)

/**
 * 构影主题（深色优先，固定深色）。
 * tasks 2.2 会把令牌迁入 `brand/` 并补齐字号阶梯、圆角、间距与动效时长。
 */
@Composable
fun GouyingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GouyingDarkColorScheme,
        content = content,
    )
}
