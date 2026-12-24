package com.gouying.app.brand.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme
import kotlin.math.atan2

/**
 * 构图移动箭头（tasks 2.3）：青色实线 + 箭头 + 虚线目标框，线条 2dp 并带深色描边，
 * 保证亮 / 暗画面上都可读（spec「AI 取景层视觉克制」）。
 *
 * 坐标为 0..1 的归一化比例；[aligned] 为 true 时线条变绿并在目标框内画对勾，
 * 同时提供文字状态（不只依赖颜色，spec「色弱也能分辨状态」）。
 *
 * @param start 箭头起点（归一化坐标）
 * @param end 箭头指向（归一化坐标）
 * @param targetBox 虚线目标框（归一化矩形），null 则不画框
 * @param aligned 是否已对齐（true 时变绿 + 对勾，不再画移动箭头）
 */
@Composable
fun GuideArrow(
    modifier: Modifier = Modifier,
    start: Offset = Offset(0.42f, 0.72f),
    end: Offset = Offset(0.62f, 0.42f),
    targetBox: Rect? = Rect(left = 0.54f, top = 0.34f, right = 0.80f, bottom = 0.64f),
    aligned: Boolean = false,
    description: String = "构图指导箭头",
) {
    val accent = if (aligned) GouyingColors.Ok else GouyingColors.Guide
    val outline = GouyingColors.Ink.copy(alpha = 0.85f)

    Canvas(
        modifier = modifier
            .testTag("guide_arrow")
            .semantics {
                contentDescription = description
                stateDescription = if (aligned) "已对齐" else "移动中"
            },
    ) {
        val width = size.width
        val height = size.height
        val widthPx = 2.dp.toPx()
        val outlinePx = widthPx + 2.dp.toPx()
        val dash = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()), 0f)

        targetBox?.let { box ->
            val rect = Rect(
                left = box.left * width,
                top = box.top * height,
                right = box.right * width,
                bottom = box.bottom * height,
            )
            val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            drawRoundRect(
                color = accent.copy(alpha = 0.08f),
                topLeft = rect.topLeft,
                size = rect.size,
                cornerRadius = corner,
            )
            drawRoundRect(
                color = outline,
                topLeft = rect.topLeft,
                size = rect.size,
                cornerRadius = corner,
                style = Stroke(width = outlinePx, pathEffect = dash),
            )
            drawRoundRect(
                color = accent,
                topLeft = rect.topLeft,
                size = rect.size,
                cornerRadius = corner,
                style = Stroke(width = widthPx, pathEffect = dash),
            )
        }

        if (!aligned) {
            val s = Offset(start.x * width, start.y * height)
            val e = Offset(end.x * width, end.y * height)
            if ((e - s).getDistance() > 0f) {
                drawLine(outline, s, e, strokeWidth = outlinePx, cap = StrokeCap.Round)
                drawLine(accent, s, e, strokeWidth = widthPx, cap = StrokeCap.Round)

                val dir = e - s
                val unit = dir / dir.getDistance()
                val perp = Offset(-unit.y, unit.x)
                val headLength = 12.dp.toPx()
                val base = e - unit * headLength
                val halfWidth = 6.dp.toPx()
                val head = Path().apply {
                    moveTo(e.x, e.y)
                    lineTo((base + perp * halfWidth).x, (base + perp * halfWidth).y)
                    lineTo((base - perp * halfWidth).x, (base - perp * halfWidth).y)
                    close()
                }
                drawPath(head, outline, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
                drawPath(head, accent)
            }
        } else {
            // 已对齐：在目标框中心（或画布中心）画对勾，避免只靠颜色表达状态
            val center = targetBox?.let { box ->
                Offset(
                    x = (box.left + box.right) / 2f * width,
                    y = (box.top + box.bottom) / 2f * height,
                )
            } ?: Offset(width / 2f, height / 2f)
            val unit = 10.dp.toPx()
            val check = Path().apply {
                moveTo(center.x - unit, center.y)
                lineTo(center.x - unit * 0.25f, center.y + unit * 0.75f)
                lineTo(center.x + unit, center.y - unit * 0.75f)
            }
            drawPath(
                check,
                outline,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawPath(
                check,
                accent,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

@Preview(name = "GuideArrow · 移动中", widthDp = 320, heightDp = 320, backgroundColor = 0xFF1F2A33)
@Composable
private fun GuideArrowMovingPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(GouyingColors.SurfaceRaised)
                .padding(GouyingSpacing.Lg),
        ) {
            GuideArrow(modifier = Modifier.matchParentSize())
        }
    }
}

@Preview(name = "GuideArrow · 已对齐", widthDp = 320, heightDp = 320, backgroundColor = 0xFF1F2A33)
@Composable
private fun GuideArrowAlignedPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(GouyingColors.SurfaceRaised)
                .padding(GouyingSpacing.Lg),
        ) {
            GuideArrow(modifier = Modifier.matchParentSize(), aligned = true)
        }
    }
}

@Preview(name = "GuideArrow · 无目标框", widthDp = 320, heightDp = 320, backgroundColor = 0xFF0E1014)
@Composable
private fun GuideArrowNoBoxPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            GuideArrow(modifier = Modifier.matchParentSize(), targetBox = null)
        }
    }
}
