package com.gouying.app.brand

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 间距阶梯（tasks 2.2）：4 / 8 / 12 / 16 / 24 / 32。 */
object GouyingSpacing {
    val Xs: Dp = 4.dp
    val Sm: Dp = 8.dp
    val Md: Dp = 12.dp
    val Lg: Dp = 16.dp
    val Xl: Dp = 24.dp
    val Xxl: Dp = 32.dp

    /** 规范阶梯的完整列表，供测试与令牌一览使用。 */
    val Scale: List<Dp> = listOf(Xs, Sm, Md, Lg, Xl, Xxl)
}

/** 圆角令牌（tasks 2.2）：卡片 20 / 胶囊 999 / 按钮 16 / 取景层提示 14。 */
object GouyingRadius {
    val Card: Dp = 20.dp
    val Pill: Dp = 999.dp
    val Button: Dp = 16.dp
    val GuideHint: Dp = 14.dp

    /** 派生：三分屏格 / 图片内部圆角 */
    val Pane: Dp = 12.dp

    /** 派生：小徽标 / 缩略图圆角 */
    val Small: Dp = 8.dp
}

/** 关键尺寸（tasks 2.2 / spec「可访问性」）。 */
object GouyingSizes {
    /** 最小触控目标：规范要求 ≥44dp，这里取 48dp 更稳。 */
    val MinTouchTarget: Dp = 48.dp

    /** 取景层线条：1.5–2dp（spec「AI 取景层视觉克制」）。 */
    val GuideLineWidth: Dp = 2.dp
}

/**
 * 动效时长（tasks 2.2）：全部 ≤ 200ms；不做循环闪烁动画。
 * 取景层淡出 / 组件状态过渡均用 [StandardMs] 或更短。
 */
object GouyingMotion {
    const val FastMs: Int = 120
    const val StandardMs: Int = 160
    const val SlowMs: Int = 200

    /** 硬上限：任何动效都不得超过 200ms。 */
    const val MaxDurationMs: Int = 200
}

/** Material 3 形状映射：小元素 8 / 提示 14 / 按钮 16 / 卡片 20。 */
val GouyingShapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(GouyingRadius.Small),
    small = RoundedCornerShape(GouyingRadius.GuideHint),
    medium = RoundedCornerShape(GouyingRadius.Button),
    large = RoundedCornerShape(GouyingRadius.Card),
    extraLarge = RoundedCornerShape(GouyingRadius.Card),
)
