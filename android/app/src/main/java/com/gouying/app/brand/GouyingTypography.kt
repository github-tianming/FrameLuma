package com.gouying.app.brand

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 字号阶梯（tasks 2.2；spec「设计令牌」）：
 * 展示 32–40 / 标题 22–26 / 正文 15–16 / 辅助 12–13。
 * 全部使用 sp，跟随系统字体缩放。
 */
object GouyingFontSizes {
    const val DisplayLarge = 40
    const val DisplayMedium = 36
    const val DisplaySmall = 32

    const val HeadlineLarge = 26
    const val HeadlineMedium = 24
    const val HeadlineSmall = 22

    const val TitleLarge = 22
    const val TitleMedium = 16
    const val TitleSmall = 15

    const val BodyLarge = 16
    const val BodyMedium = 15
    const val BodySmall = 13

    const val LabelLarge = 13
    const val LabelMedium = 13
    const val LabelSmall = 12
}

/**
 * 构影 Material 3 字体系统（系统无衬线：ColorOS 上即 MiSans，随系统回退）。
 * 字重：展示 / 标题用 Bold–SemiBold，正文 Normal，辅助 Medium。
 */
val GouyingTypography: Typography = Typography(
    displayLarge = TextStyle(
        fontSize = GouyingFontSizes.DisplayLarge.sp,
        lineHeight = 48.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontSize = GouyingFontSizes.DisplayMedium.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
    ),
    displaySmall = TextStyle(
        fontSize = GouyingFontSizes.DisplaySmall.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
    ),
    headlineLarge = TextStyle(
        fontSize = GouyingFontSizes.HeadlineLarge.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
    ),
    headlineMedium = TextStyle(
        fontSize = GouyingFontSizes.HeadlineMedium.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    headlineSmall = TextStyle(
        fontSize = GouyingFontSizes.HeadlineSmall.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleLarge = TextStyle(
        fontSize = GouyingFontSizes.TitleLarge.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontSize = GouyingFontSizes.TitleMedium.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = TextStyle(
        fontSize = GouyingFontSizes.TitleSmall.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium,
    ),
    bodyLarge = TextStyle(
        fontSize = GouyingFontSizes.BodyLarge.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = GouyingFontSizes.BodyMedium.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodySmall = TextStyle(
        fontSize = GouyingFontSizes.BodySmall.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = TextStyle(
        fontSize = GouyingFontSizes.LabelLarge.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelMedium = TextStyle(
        fontSize = GouyingFontSizes.LabelMedium.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelSmall = TextStyle(
        fontSize = GouyingFontSizes.LabelSmall.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
    ),
)
