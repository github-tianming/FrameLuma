package com.gouying.app.brand.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingRadius
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme
import kotlin.math.round

/** 被锁定的其他参数（如「快门 1/125」）。 */
data class LockedParam(
    val label: String,
    val value: String,
) {
    val displayText: String get() = "$label $value · 锁定"
}

/** Material Slider 的 steps 参数：总档位数 N 对应中间刻度 N-2（至少 0）。 */
fun sliderStepsFor(stepCount: Int): Int = (stepCount - 2).coerceAtLeast(0)

/** 给定连续值落在第几个档位（0..stepCount-1），用于刻度高亮与测试。 */
fun stepIndexFor(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    stepCount: Int,
): Int {
    if (stepCount <= 1) return 0
    val span = range.endInclusive - range.start
    if (span <= 0f) return 0
    val fraction = ((value - range.start) / span).coerceIn(0f, 1f)
    return round(fraction * (stepCount - 1)).toInt().coerceIn(0, stepCount - 1)
}

/**
 * 变量滑条（tasks 2.3）：档位刻度 + 当前值 + 锁定参数条。
 *
 * 实验台同一时刻只改一个变量，其余参数以 [lockedParams] 列在滑条下方，
 * 配合 [lockSummary]（如「只改 ISO」）明确控制变量（spec「三分屏组件标签齐全」）。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParamSlider(
    label: String,
    currentValue: String,
    steps: List<String>,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    lockedParams: List<LockedParam> = emptyList(),
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    lockSummary: String? = null,
    enabled: Boolean = true,
) {
    val clampedValue = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val activeIndex = stepIndexFor(clampedValue, valueRange, steps.size)

    Column(
        modifier = modifier
            .testTag("param_slider")
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = GouyingColors.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = currentValue,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) GouyingColors.Light else GouyingColors.Muted,
                maxLines = 1,
                modifier = Modifier.testTag("param_slider_value"),
            )
        }

        Slider(
            value = clampedValue,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = sliderStepsFor(steps.size),
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = GouyingColors.Light,
                activeTrackColor = GouyingColors.Light,
                inactiveTrackColor = GouyingColors.Line,
                activeTickColor = GouyingColors.Ink.copy(alpha = 0.5f),
                inactiveTickColor = GouyingColors.Muted.copy(alpha = 0.6f),
                disabledThumbColor = GouyingColors.Muted,
                disabledActiveTrackColor = GouyingColors.Line,
                disabledInactiveTrackColor = GouyingColors.Line,
                disabledActiveTickColor = GouyingColors.Ink.copy(alpha = 0.4f),
                disabledInactiveTickColor = GouyingColors.Muted.copy(alpha = 0.4f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("param_slider_control")
                .semantics { contentDescription = "$label 当前 $currentValue" },
        )

        if (steps.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("param_slider_ticks"),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                steps.forEachIndexed { index, step ->
                    Text(
                        text = step,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (index == activeIndex && enabled) GouyingColors.Paper else GouyingColors.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (lockSummary != null || lockedParams.isNotEmpty()) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = GouyingSpacing.Xs)
                    .testTag("param_locked_bar"),
                horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
            ) {
                if (lockSummary != null) {
                    LockChip(
                        text = lockSummary,
                        highlight = true,
                        modifier = Modifier.testTag("param_lock_summary"),
                    )
                }
                lockedParams.forEach { param ->
                    LockChip(text = param.displayText)
                }
            }
        }
    }
}

@Composable
private fun LockChip(
    text: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
) {
    val shape = RoundedCornerShape(GouyingRadius.Pill)
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = if (highlight) GouyingColors.Light else GouyingColors.Muted,
        maxLines = 1,
        modifier = modifier
            .clip(shape)
            .background(if (highlight) GouyingColors.Light.copy(alpha = 0.12f) else GouyingColors.SurfaceRaised)
            .border(1.dp, if (highlight) GouyingColors.Light.copy(alpha = 0.45f) else GouyingColors.Line, shape)
            .padding(horizontal = GouyingSpacing.Md, vertical = GouyingSpacing.Xs),
    )
}

@Preview(name = "ParamSlider · 白平衡 + 锁定参数", widthDp = 390, heightDp = 260, backgroundColor = 0xFF0E1014)
@Composable
private fun ParamSliderPreview() {
    GouyingTheme {
        Column(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
            verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Md),
        ) {
            ParamSlider(
                label = "变量滑条 · 色温",
                currentValue = "8000K",
                steps = listOf("冷 3200K", "标准 5500K", "暖 8000K"),
                value = 1f,
                onValueChange = {},
                lockSummary = "只改 WB",
                lockedParams = listOf(
                    LockedParam("快门", "1/125"),
                    LockedParam("ISO", "100"),
                    LockedParam("对焦", "AF"),
                    LockedParam("EV", "0"),
                ),
            )
        }
    }
}

@Preview(name = "ParamSlider · 禁用态 + 无锁定条", widthDp = 390, heightDp = 200, backgroundColor = 0xFF0E1014)
@Composable
private fun ParamSliderDisabledPreview() {
    GouyingTheme {
        Column(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            ParamSlider(
                label = "ISO · 长文案用于测试换行与截断",
                currentValue = "3200",
                steps = listOf("100", "400", "800", "1600", "3200"),
                value = 4f,
                valueRange = 0f..4f,
                onValueChange = {},
                enabled = false,
            )
        }
    }
}

@Preview(name = "ParamSlider · 空档位 + 空值", widthDp = 390, heightDp = 180, backgroundColor = 0xFF0E1014)
@Composable
private fun ParamSliderEmptyPreview() {
    GouyingTheme {
        Column(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            ParamSlider(
                label = "变量",
                currentValue = "",
                steps = emptyList(),
                value = 0.5f,
                onValueChange = {},
                lockSummary = "只改此变量",
            )
        }
    }
}
