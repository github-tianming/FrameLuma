package com.gouying.app.brand.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingMotion
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme

/** 「可以拍」的准备度阈值：≥80 提示可以拍，但从不阻止用户按快门（design.md 决策 12）。 */
const val READY_THRESHOLD: Int = 80

/** 准备度收敛到 0–100。 */
fun clampReadiness(score: Int): Int = score.coerceIn(0, 100)

/** 是否达到「可以拍」。 */
fun isReady(score: Int): Boolean = clampReadiness(score) >= READY_THRESHOLD

/** 准备度文字：≥80「可以拍」，否则「再调整一下」。 */
fun readyLabel(score: Int): String = if (isReady(score)) "可以拍" else "再调整一下"

/**
 * 快门周围 0–100 准备度环（tasks 2.3）。
 *
 * - 环进度带 ≤200ms 过渡（[GouyingMotion.StandardMs]），不做循环闪烁；
 * - 达到 [READY_THRESHOLD] 时显示「可以拍」，颜色由指导青转为通过绿，同时配文字；
 * - [caption] 可显示如「准备度 86 · 光线 82」的次级说明。
 */
@Composable
fun ReadyRing(
    score: Int,
    modifier: Modifier = Modifier,
    diameter: Dp = 64.dp,
    strokeWidth: Dp = 5.dp,
    caption: String? = null,
    showScore: Boolean = true,
    showLabel: Boolean = true,
) {
    val clamped = clampReadiness(score)
    val ready = isReady(clamped)
    val accent = if (ready) GouyingColors.Ok else GouyingColors.Guide
    val progress by animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = tween(durationMillis = GouyingMotion.StandardMs),
        label = "ready_ring_progress",
    )

    Column(
        modifier = modifier
            .testTag("ready_ring")
            .semantics(mergeDescendants = true) {
                contentDescription = "准备度 $clamped，${readyLabel(clamped)}"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs),
    ) {
        Box(modifier = Modifier.size(diameter), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = strokeWidth.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)

                drawArc(
                    color = GouyingColors.Paper.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                if (progress > 0f) {
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
            }
            if (showScore) {
                Text(
                    text = clamped.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = GouyingColors.Paper,
                )
            }
        }
        if (showLabel) {
            Text(
                text = readyLabel(clamped),
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                modifier = Modifier.testTag("ready_ring_label"),
            )
        }
        if (!caption.isNullOrBlank()) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = GouyingColors.Muted,
            )
        }
    }
}

@Preview(name = "ReadyRing · 可以拍 86", widthDp = 200, heightDp = 200, backgroundColor = 0xFF0E1014)
@Composable
private fun ReadyRingReadyPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Xl),
        ) {
            ReadyRing(score = 86, caption = "准备度 86 · 光线 82")
        }
    }
}

@Preview(name = "ReadyRing · 未就绪 42", widthDp = 200, heightDp = 200, backgroundColor = 0xFF0E1014)
@Composable
private fun ReadyRingNotReadyPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Xl),
        ) {
            ReadyRing(score = 42, caption = "准备度 42")
        }
    }
}

@Preview(name = "ReadyRing · 边界 80 / 空 caption", widthDp = 200, heightDp = 200, backgroundColor = 0xFF0E1014)
@Composable
private fun ReadyRingBoundaryPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Xl),
        ) {
            ReadyRing(score = 80, caption = null)
        }
    }
}
