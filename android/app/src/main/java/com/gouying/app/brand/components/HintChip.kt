package com.gouying.app.brand.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingRadius
import com.gouying.app.brand.GouyingSizes
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme

/** 取景层提示单行上限：14 个字符（含省略号占位）。 */
const val HINT_MAX_CHARS: Int = 14

/**
 * 把任意提示文案收敛成「单行、≤14 字」：
 * 折叠换行与连续空白；超长时保留前 13 字并补一个省略号（总长 ≤14）。
 */
fun clampHintText(raw: String): String {
    val normalized = raw.trim().replace(Regex("\\s+"), " ")
    if (normalized.length <= HINT_MAX_CHARS) return normalized
    return normalized.take(HINT_MAX_CHARS - 1).trimEnd() + "…"
}

/**
 * 取景层提示胶囊（tasks 2.3；spec「关键组件规范」）。
 *
 * - 深色半透明底 + 浅色文字，强光画面也能读；
 * - 单行 ≤14 字，超出截断；
 * - 可选一键操作（如「切 2x」），触控目标 ≥48dp；
 * - 置于快门上方、避开人脸的区域由调用方（AI 相机页面 tasks 13.6）负责布局。
 */
@Composable
fun HintChip(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    contentDescription: String? = null,
) {
    val displayText = remember(text) { clampHintText(text) }
    val shape = RoundedCornerShape(GouyingRadius.GuideHint)
    val hasAction = actionLabel != null && onAction != null

    Row(
        modifier = modifier
            .testTag("hint_chip")
            .clip(shape)
            .background(GouyingColors.Scrim)
            .border(1.dp, GouyingColors.Line, shape)
            .padding(
                start = GouyingSpacing.Lg,
                end = if (hasAction) GouyingSpacing.Sm else GouyingSpacing.Lg,
                top = GouyingSpacing.Sm,
                bottom = GouyingSpacing.Sm,
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Md),
    ) {
        Text(
            text = displayText,
            style = MaterialTheme.typography.bodyLarge,
            color = GouyingColors.Paper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (hasAction) {
            Box(
                modifier = Modifier
                    .testTag("hint_chip_action")
                    .sizeIn(minWidth = GouyingSizes.MinTouchTarget, minHeight = GouyingSizes.MinTouchTarget)
                    .clip(RoundedCornerShape(GouyingRadius.Pill))
                    .background(Color(0x2458C4C0))
                    .clickable(role = Role.Button, onClick = requireNotNull(onAction))
                    .padding(horizontal = GouyingSpacing.Sm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = requireNotNull(actionLabel),
                    style = MaterialTheme.typography.titleSmall,
                    color = GouyingColors.Guide,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(name = "HintChip · 默认", widthDp = 390, heightDp = 120, backgroundColor = 0xFF0E1014)
@Composable
private fun HintChipDefaultPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            HintChip(
                text = "后退半步，让主体落在右上三分点",
                actionLabel = "切 2x",
                onAction = {},
            )
        }
    }
}

@Preview(name = "HintChip · 超长文案截断", widthDp = 390, heightDp = 120, backgroundColor = 0xFF0E1014)
@Composable
private fun HintChipLongTextPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.SurfaceRaised)
                .padding(GouyingSpacing.Lg),
        ) {
            HintChip(text = "往右移半步再把手机放低一点让主体落在右上三分点")
        }
    }
}

@Preview(name = "HintChip · 空文案", widthDp = 390, heightDp = 120, backgroundColor = 0xFF0E1014)
@Composable
private fun HintChipEmptyPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            HintChip(text = "")
        }
    }
}
