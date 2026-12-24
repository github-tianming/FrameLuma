package com.gouying.app.brand

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * 令牌一览（tasks 2.2 验证：Compose Preview 渲染令牌一览）。
 * 在 Android Studio 的 Preview 中查看色板、字号阶梯、间距、圆角与动效时长。
 */
@Preview(name = "品牌令牌一览", widthDp = 390, heightDp = 900, backgroundColor = 0xFF0E1014)
@Composable
fun GouyingTokensPreview() {
    GouyingTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Xl),
            verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Lg),
        ) {
            Text(
                text = "构影 · 设计令牌",
                style = MaterialTheme.typography.headlineMedium,
                color = GouyingColors.Paper,
            )

            // ── 色板 ──────────────────────────────────────────────────────────
            Text(
                text = "色彩",
                style = MaterialTheme.typography.titleSmall,
                color = GouyingColors.Muted,
            )
            val swatches = listOf(
                "ink #0E1014" to GouyingColors.Ink,
                "surface #171A21" to GouyingColors.Surface,
                "raised #20242E" to GouyingColors.SurfaceRaised,
                "paper #F5F0E6" to GouyingColors.Paper,
                "muted #9AA1AF" to GouyingColors.Muted,
                "light #FFB454" to GouyingColors.Light,
                "lightDeep #F28C28" to GouyingColors.LightDeep,
                "guide #58C4C0" to GouyingColors.Guide,
                "warn #FF6B5E" to GouyingColors.Warn,
                "ok #6FCF97" to GouyingColors.Ok,
                "line #2A2F3A" to GouyingColors.Line,
            )
            swatches.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
                ) {
                    rowItems.forEach { (label, color) ->
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(color, CircleShape)
                                    .border(1.dp, GouyingColors.Line, CircleShape),
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = GouyingColors.Muted,
                            )
                        }
                    }
                }
            }

            // ── 字号阶梯 ──────────────────────────────────────────────────────
            Text(
                text = "字号阶梯",
                style = MaterialTheme.typography.titleSmall,
                color = GouyingColors.Muted,
            )
            Text("展示 40 · 构图有章", style = MaterialTheme.typography.displayLarge, color = GouyingColors.Paper)
            Text("标题 24 · 光影有法", style = MaterialTheme.typography.headlineMedium, color = GouyingColors.Paper)
            Text("正文 16 · 先操作，再原理，最后一句口诀", style = MaterialTheme.typography.bodyLarge, color = GouyingColors.Paper)
            Text("辅助 13 · 本地数据 · 无服务端", style = MaterialTheme.typography.labelLarge, color = GouyingColors.Muted)

            // ── 间距 ──────────────────────────────────────────────────────────
            Text(
                text = "间距 4 / 8 / 12 / 16 / 24 / 32",
                style = MaterialTheme.typography.titleSmall,
                color = GouyingColors.Muted,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs),
                verticalAlignment = Alignment.Bottom,
            ) {
                GouyingSpacing.Scale.forEach { spacing ->
                    Box(
                        modifier = Modifier
                            .width(spacing)
                            .height(24.dp)
                            .background(GouyingColors.Light, RoundedCornerShape(2.dp)),
                    )
                }
            }

            // ── 圆角与动效 ────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
            ) {
                listOf(
                    "卡片 20" to GouyingRadius.Card,
                    "按钮 16" to GouyingRadius.Button,
                    "提示 14" to GouyingRadius.GuideHint,
                    "胶囊" to GouyingRadius.Pill,
                ).forEach { (label, radius) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .background(GouyingColors.SurfaceRaised, RoundedCornerShape(radius))
                            .border(1.dp, GouyingColors.Line, RoundedCornerShape(radius)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = GouyingColors.Paper,
                        )
                    }
                }
            }
            Text(
                text = "动效 ${GouyingMotion.FastMs} / ${GouyingMotion.StandardMs} / ${GouyingMotion.SlowMs} ms（上限 ${GouyingMotion.MaxDurationMs} ms）· 触控 ≥ ${GouyingSizes.MinTouchTarget.value.toInt()}dp",
                style = MaterialTheme.typography.labelSmall,
                color = GouyingColors.Muted,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(GouyingColors.lightBrush(), RoundedCornerShape(GouyingRadius.Button)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "主按钮 · 光渐变",
                    style = MaterialTheme.typography.bodyLarge,
                    color = GouyingColors.Ink,
                )
            }
        }
    }
}
