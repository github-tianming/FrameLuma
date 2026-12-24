package com.gouying.app.brand.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingRadius
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme

/** 课时内容的三段结构：先操作 → 再原理 → 一句口诀（design.md 决策 11 写作规则）。 */
data class StepFlowContent(
    val actions: List<String>,
    val principle: String,
    val mnemonic: String,
)

/**
 * 步骤流（tasks 2.3）：先操作 → 再原理 → 一句口诀。
 *
 * 操作步骤编号列表；原理放在独立小节；口诀用琥珀描边卡片强调重点（Learning 重点语义）。
 */
@Composable
fun StepFlow(
    content: StepFlowContent,
    modifier: Modifier = Modifier,
) {
    val sectionShape = RoundedCornerShape(GouyingRadius.Card)
    val sectionModifier = Modifier
        .fillMaxWidth()
        .clip(sectionShape)
        .background(GouyingColors.Surface)
        .border(1.dp, GouyingColors.Line, sectionShape)
        .padding(GouyingSpacing.Lg)

    Column(
        modifier = modifier
            .testTag("step_flow")
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Md),
    ) {
        // ① 先操作
        Column(
            modifier = sectionModifier.testTag("step_flow_action"),
            verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
        ) {
            StepFlowHeader(number = "1", title = "先操作", tint = GouyingColors.Light)
            if (content.actions.isEmpty()) {
                Text(
                    text = "本课没有操作步骤",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GouyingColors.Muted,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm)) {
                    content.actions.forEachIndexed { index, action ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(GouyingColors.Light.copy(alpha = 0.16f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GouyingColors.Light,
                                )
                            }
                            Text(
                                text = action,
                                style = MaterialTheme.typography.bodyLarge,
                                color = GouyingColors.Paper,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // ② 再原理
        Column(
            modifier = sectionModifier.testTag("step_flow_principle"),
            verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
        ) {
            StepFlowHeader(number = "2", title = "再原理", tint = GouyingColors.Muted)
            Text(
                text = content.principle,
                style = MaterialTheme.typography.bodyMedium,
                color = GouyingColors.Paper,
            )
        }

        // ③ 一句口诀
        Column(
            modifier = Modifier
                .testTag("step_flow_mnemonic")
                .fillMaxWidth()
                .clip(RoundedCornerShape(GouyingRadius.Button))
                .background(GouyingColors.SurfaceRaised)
                .border(1.dp, GouyingColors.Light.copy(alpha = 0.45f), RoundedCornerShape(GouyingRadius.Button))
                .padding(GouyingSpacing.Lg),
            verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs),
        ) {
            StepFlowHeader(number = "3", title = "一句口诀", tint = GouyingColors.Light)
            Text(
                text = content.mnemonic,
                style = MaterialTheme.typography.titleMedium,
                color = GouyingColors.Paper,
            )
        }
    }
}

@Composable
private fun StepFlowHeader(
    number: String,
    title: String,
    tint: androidx.compose.ui.graphics.Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(tint.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = tint,
        )
    }
}

@Preview(name = "StepFlow · 完整课时", widthDp = 390, heightDp = 560, backgroundColor = 0xFF0E1014)
@Composable
private fun StepFlowPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            StepFlow(
                content = StepFlowContent(
                    actions = listOf(
                        "打开构影 → 三分屏实验，变量选「白平衡」",
                        "把三格分别拖到偏冷、标准、偏暖",
                        "观察哪一格里的白纸最接近眼睛看到的白",
                    ),
                    principle = "白平衡告诉手机「现在的光是什么颜色」。色温数值越低画面越偏冷蓝，越高越偏暖黄；找中性物做参照最可靠。",
                    mnemonic = "白平衡，就是告诉手机「现在的光是什么颜色」。",
                ),
            )
        }
    }
}

@Preview(name = "StepFlow · 空操作步骤", widthDp = 390, heightDp = 400, backgroundColor = 0xFF0E1014)
@Composable
private fun StepFlowEmptyPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            StepFlow(
                content = StepFlowContent(
                    actions = emptyList(),
                    principle = "原理说明文字，这里故意留空操作步骤。",
                    mnemonic = "先拍，再看，再改。",
                ),
            )
        }
    }
}

@Preview(name = "StepFlow · 超长文案", widthDp = 390, heightDp = 640, backgroundColor = 0xFF0E1014)
@Composable
private fun StepFlowLongPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            StepFlow(
                content = StepFlowContent(
                    actions = listOf(
                        "第一步是很长很长的一条操作说明，用来验证在窄屏下文字会正常换行，不会溢出卡片边界，也不会遮挡后续步骤。",
                        "第二步同样很长，也要能正常换行显示，行高保持舒适。",
                    ),
                    principle = "原理部分同样是一段很长的文案，用来验证不同字号与行高在真实设备上的可读性，并确认卡片不会因为长文本而裁切内容。",
                    mnemonic = "一句口诀也可以很长：先走近再变焦，先构图再按快门，光从哪里来心要里有数。",
                ),
            )
        }
    }
}
