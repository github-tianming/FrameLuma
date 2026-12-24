package com.gouying.app.brand.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingRadius
import com.gouying.app.brand.GouyingSizes
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme

/**
 * 实验卡（tasks 2.3 / spec「关键组件规范」）：标题 + 三格参数摘要 + 来源徽标。
 * 真正合成三格 PNG 的导出由 tasks 7.7 的 ExperimentCardComposer 负责；
 * 本组件用于列表 / 详情中的统一展示与点击入口。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExperimentCard(
    title: String,
    parameterLabels: List<String>,
    modifier: Modifier = Modifier,
    badge: SplitPaneBadge? = null,
    sourceNote: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(GouyingRadius.Card)
    Column(
        modifier = modifier
            .testTag("experiment_card")
            .fillMaxWidth()
            .heightIn(min = GouyingSizes.MinTouchTarget)
            .clip(shape)
            .background(GouyingColors.Surface)
            .border(1.dp, GouyingColors.Line, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(GouyingSpacing.Lg),
        verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = GouyingColors.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (badge != null) {
                Text(
                    text = badge.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = GouyingColors.Paper,
                    modifier = Modifier
                        .padding(start = GouyingSpacing.Md)
                        .clip(RoundedCornerShape(GouyingRadius.Pill))
                        .background(GouyingColors.Scrim)
                        .border(1.dp, GouyingColors.Line, RoundedCornerShape(GouyingRadius.Pill))
                        .padding(horizontal = GouyingSpacing.Sm, vertical = 2.dp)
                        .testTag("experiment_card_badge"),
                )
            }
        }
        if (parameterLabels.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs),
            ) {
                parameterLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = GouyingColors.Paper,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(GouyingRadius.Small))
                            .background(GouyingColors.SurfaceRaised)
                            .padding(horizontal = GouyingSpacing.Sm, vertical = GouyingSpacing.Xs),
                    )
                }
            }
        }
        if (!sourceNote.isNullOrBlank()) {
            Text(
                text = sourceNote,
                style = MaterialTheme.typography.labelSmall,
                color = GouyingColors.Muted,
            )
        }
    }
}

@Preview(name = "ExperimentCard · 默认", widthDp = 390, heightDp = 180, backgroundColor = 0xFF0E1014)
@Composable
private fun ExperimentCardPreview() {
    GouyingTheme {
        Column(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            ExperimentCard(
                title = "白平衡 · 三分屏实验",
                parameterLabels = listOf("5500K · 基准", "3200K · 偏冷", "8000K · 偏暖"),
                badge = SplitPaneBadge.Simulated,
                sourceNote = "模拟为近似效果，最终以实时实拍为准",
                onClick = {},
            )
        }
    }
}

@Preview(name = "ExperimentCard · 空参数 + 实时", widthDp = 390, heightDp = 150, backgroundColor = 0xFF0E1014)
@Composable
private fun ExperimentCardEmptyPreview() {
    GouyingTheme {
        Column(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            ExperimentCard(
                title = "ISO · 噪点与亮度的交易",
                parameterLabels = emptyList(),
                badge = SplitPaneBadge.Live,
                sourceNote = null,
            )
        }
    }
}
