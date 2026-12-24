package com.gouying.app.brand.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingRadius
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * 主光方向示意（tasks 2.3）：琥珀色虚线 + 光源（太阳）图标 + 可选标签。
 *
 * 琥珀色只用于教学重点与主光示意（spec「指导青只用于指导元素」）。
 * 线条 2dp，带深色描边；坐标为 0..1 归一化比例，标签固定左上角。
 */
@Composable
fun LightMarker(
    modifier: Modifier = Modifier,
    from: Offset = Offset(0.12f, 0.26f),
    to: Offset = Offset(0.42f, 0.60f),
    label: String? = "主光来自左侧",
    description: String = "主光方向示意",
) {
    val outline = GouyingColors.Ink.copy(alpha = 0.85f)

    Box(
        modifier = modifier
            .testTag("light_marker")
            .semantics { contentDescription = description },
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val lineWidth = 2.dp.toPx()
            val s = Offset(from.x * size.width, from.y * size.height)
            val e = Offset(to.x * size.width, to.y * size.height)
            val dash = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 6.dp.toPx()), 0f)

            // 光源图标：中心圆 + 光晕 + 8 根短线
            val sunRadius = 5.dp.toPx()
            drawCircle(
                color = GouyingColors.Light.copy(alpha = 0.18f),
                radius = sunRadius * 2.4f,
                center = s,
            )
            drawCircle(color = GouyingColors.Light, radius = sunRadius, center = s)
            for (index in 0 until 8) {
                val angle = Math.toRadians((index * 45).toDouble())
                val inner = sunRadius + 4.dp.toPx()
                val outer = sunRadius + 8.dp.toPx()
                val start = Offset(
                    x = s.x + cos(angle).toFloat() * inner,
                    y = s.y + sin(angle).toFloat() * inner,
                )
                val end = Offset(
                    x = s.x + cos(angle).toFloat() * outer,
                    y = s.y + sin(angle).toFloat() * outer,
                )
                drawLine(
                    color = outline,
                    start = start,
                    end = end,
                    strokeWidth = lineWidth + 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = GouyingColors.Light,
                    start = start,
                    end = end,
                    strokeWidth = lineWidth,
                    cap = StrokeCap.Round,
                )
            }

            // 主光方向虚线（带深色描边）
            if ((e - s).getDistance() > 0f) {
                drawLine(
                    color = outline,
                    start = s,
                    end = e,
                    strokeWidth = lineWidth + 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = dash,
                )
                drawLine(
                    color = GouyingColors.Light,
                    start = s,
                    end = e,
                    strokeWidth = lineWidth,
                    cap = StrokeCap.Round,
                    pathEffect = dash,
                )

                val dir = e - s
                val unit = dir / dir.getDistance()
                val perp = Offset(-unit.y, unit.x)
                val base = e - unit * 11.dp.toPx()
                val half = 5.5.dp.toPx()
                val head = Path().apply {
                    moveTo(e.x, e.y)
                    lineTo((base + perp * half).x, (base + perp * half).y)
                    lineTo((base - perp * half).x, (base - perp * half).y)
                    close()
                }
                drawPath(head, outline, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
                drawPath(head, GouyingColors.Light)
            }
        }

        if (!label.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(GouyingSpacing.Sm)
                    .clip(RoundedCornerShape(GouyingRadius.Pill))
                    .background(GouyingColors.Scrim)
                    .border(1.dp, GouyingColors.Line, RoundedCornerShape(GouyingRadius.Pill))
                    .padding(horizontal = GouyingSpacing.Md, vertical = GouyingSpacing.Xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(GouyingColors.Light, CircleShape),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = GouyingColors.Light,
                    maxLines = 1,
                    modifier = Modifier.testTag("light_marker_label"),
                )
            }
        }
    }
}

@Preview(name = "LightMarker · 带标签", widthDp = 320, heightDp = 320, backgroundColor = 0xFF1F2A33)
@Composable
private fun LightMarkerLabelPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(GouyingColors.SurfaceRaised)
                .padding(GouyingSpacing.Lg),
        ) {
            LightMarker(modifier = Modifier.matchParentSize())
        }
    }
}

@Preview(name = "LightMarker · 无标签", widthDp = 320, heightDp = 320, backgroundColor = 0xFF0E1014)
@Composable
private fun LightMarkerNoLabelPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            LightMarker(modifier = Modifier.matchParentSize(), label = null)
        }
    }
}

@Preview(name = "LightMarker · 长标签", widthDp = 320, heightDp = 320, backgroundColor = 0xFF1F2A33)
@Composable
private fun LightMarkerLongLabelPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(GouyingColors.SurfaceRaised)
                .padding(GouyingSpacing.Lg),
        ) {
            LightMarker(
                modifier = Modifier.matchParentSize(),
                label = "主光来自左前方 45° · 侧逆光",
                from = Offset(0.14f, 0.30f),
                to = Offset(0.46f, 0.62f),
            )
        }
    }
}
