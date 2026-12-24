package com.gouying.app.brand

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * 构影深色配色方案（tasks 2.2）。
 * 固定深色：spec 允许未来支持浅色，但 tasks 2.2 明确「跟随系统仅限深色」，因此不随系统浅色切换。
 */
internal val GouyingDarkColorScheme = darkColorScheme(
    primary = GouyingColors.Light,
    onPrimary = GouyingColors.Ink,
    primaryContainer = GouyingColors.SurfaceRaised,
    onPrimaryContainer = GouyingColors.Paper,
    inversePrimary = GouyingColors.LightDeep,
    secondary = GouyingColors.Guide,
    onSecondary = GouyingColors.Ink,
    secondaryContainer = GouyingColors.SurfaceRaised,
    onSecondaryContainer = GouyingColors.Guide,
    tertiary = GouyingColors.Ok,
    onTertiary = GouyingColors.Ink,
    tertiaryContainer = GouyingColors.SurfaceRaised,
    onTertiaryContainer = GouyingColors.Ok,
    background = GouyingColors.Ink,
    onBackground = GouyingColors.Paper,
    surface = GouyingColors.Surface,
    onSurface = GouyingColors.Paper,
    surfaceVariant = GouyingColors.SurfaceRaised,
    onSurfaceVariant = GouyingColors.Muted,
    surfaceTint = GouyingColors.Light,
    inverseSurface = GouyingColors.Paper,
    inverseOnSurface = GouyingColors.Ink,
    error = GouyingColors.Warn,
    onError = GouyingColors.Ink,
    errorContainer = GouyingColors.SurfaceRaised,
    onErrorContainer = GouyingColors.Warn,
    outline = GouyingColors.Line,
    outlineVariant = GouyingColors.Line,
    scrim = GouyingColors.Ink,
    surfaceBright = GouyingColors.SurfaceRaised,
    surfaceDim = GouyingColors.Ink,
    surfaceContainer = GouyingColors.Surface,
    surfaceContainerHigh = GouyingColors.SurfaceRaised,
    surfaceContainerHighest = GouyingColors.SurfaceRaised,
    surfaceContainerLow = GouyingColors.Surface,
    surfaceContainerLowest = GouyingColors.Ink,
)

/**
 * 构影主题（tasks 2.2）：深色优先，固定深色。
 *
 * 用法与 MaterialTheme 一致：`GouyingTheme { ... }`，内部通过 `MaterialTheme.colorScheme` /
 * `MaterialTheme.typography` / `MaterialTheme.shapes` 取令牌，或直接引用 [GouyingColors] 等对象。
 */
@Composable
fun GouyingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GouyingDarkColorScheme,
        typography = GouyingTypography,
        shapes = GouyingShapes,
        content = content,
    )
}
