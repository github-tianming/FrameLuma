package com.gouying.app.brand.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingRadius
import com.gouying.app.brand.GouyingSizes
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme

/** 自检卡三个选项（文案固定，spec / tasks 2.3）。 */
enum class SelfCheckOption(val label: String, val testTagKey: String) {
    Found("找到了", "found"),
    NotFound("没找到", "not_found"),
    Different("和我的不一样", "different"),
}

/** 选中「没找到 / 和我的不一样」时的说明：记为内容/界面差异，允许跳过。 */
const val SELF_CHECK_SKIP_NOTE: String = "记为本机界面差异，不影响本课完成，可跳过"

/** 选项对应的补充说明：仅「没找到 / 和我的不一样」有。 */
fun selfCheckNote(option: SelfCheckOption?): String? = when (option) {
    SelfCheckOption.NotFound, SelfCheckOption.Different -> SELF_CHECK_SKIP_NOTE
    SelfCheckOption.Found, null -> null
}

/** 是否允许跳过本课（选了「没找到 / 和我的不一样」）。 */
fun isSelfCheckSkippable(option: SelfCheckOption?): Boolean =
    option == SelfCheckOption.NotFound || option == SelfCheckOption.Different

/**
 * 自检卡（tasks 2.3）：问题 + 「找到了 / 没找到 / 和我的不一样」。
 *
 * - 每个选项整行可点、最小高度 48dp，带单选语义；
 * - 选「没找到 / 和我的不一样」时显示说明 [SELF_CHECK_SKIP_NOTE]（可由调用方覆盖 [note]）；
 * - 选中状态同时用边框 + 实心圆点 + 语义 selected 表达，不只依赖颜色。
 */
@Composable
fun SelfCheckCard(
    question: String,
    selected: SelfCheckOption?,
    onSelect: (SelfCheckOption) -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
) {
    val shape = RoundedCornerShape(GouyingRadius.Card)
    val displayNote = note ?: selfCheckNote(selected)

    Column(
        modifier = modifier
            .testTag("self_check_card")
            .fillMaxWidth()
            .clip(shape)
            .background(GouyingColors.Surface)
            .border(1.dp, GouyingColors.Line, shape)
            .padding(GouyingSpacing.Lg),
        verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Md),
    ) {
        Text(
            text = "在你的设备上找找看",
            style = MaterialTheme.typography.labelLarge,
            color = GouyingColors.Light,
        )
        Text(
            text = question,
            style = MaterialTheme.typography.bodyLarge,
            color = GouyingColors.Paper,
            modifier = Modifier.testTag("self_check_question"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm)) {
            SelfCheckOption.entries.forEach { option ->
                val isSelected = option == selected
                val optionShape = RoundedCornerShape(GouyingRadius.Pane)
                Row(
                    modifier = Modifier
                        .testTag("self_check_option_${option.testTagKey}")
                        .fillMaxWidth()
                        .heightIn(min = GouyingSizes.MinTouchTarget)
                        .clip(optionShape)
                        .background(
                            if (isSelected) GouyingColors.Guide.copy(alpha = 0.12f) else GouyingColors.SurfaceRaised,
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) GouyingColors.Guide else GouyingColors.Line,
                            shape = optionShape,
                        )
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onSelect(option) },
                        )
                        .padding(horizontal = GouyingSpacing.Md, vertical = GouyingSpacing.Sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Md),
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) GouyingColors.Guide else GouyingColors.Muted,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(GouyingColors.Guide, CircleShape),
                            )
                        }
                    }
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSelected) GouyingColors.Paper else GouyingColors.Muted,
                    )
                    if (isSelected) {
                        Text(
                            text = "已选",
                            style = MaterialTheme.typography.labelSmall,
                            color = GouyingColors.Guide,
                        )
                    }
                }
            }
        }

        if (!displayNote.isNullOrBlank()) {
            Text(
                text = displayNote,
                style = MaterialTheme.typography.labelLarge,
                color = GouyingColors.Muted,
                modifier = Modifier.testTag("self_check_note"),
            )
        }
    }
}

@Preview(name = "SelfCheckCard · 未选", widthDp = 390, heightDp = 300, backgroundColor = 0xFF0E1014)
@Composable
private fun SelfCheckCardUnselectedPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            SelfCheckCard(
                question = "打开系统相机【更多 → 专业】，能看到 ISO、快门、白平衡、EV 四个滑块吗？",
                selected = null,
                onSelect = {},
            )
        }
    }
}

@Preview(name = "SelfCheckCard · 已选「和我的不一样」", widthDp = 390, heightDp = 340, backgroundColor = 0xFF0E1014)
@Composable
private fun SelfCheckCardDifferentPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            SelfCheckCard(
                question = "打开相册编辑器，能找到「自然饱和度」吗？",
                selected = SelfCheckOption.Different,
                onSelect = {},
            )
        }
    }
}

@Preview(name = "SelfCheckCard · 长问题 + 空文案", widthDp = 390, heightDp = 360, backgroundColor = 0xFF0E1014)
@Composable
private fun SelfCheckCardLongPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            SelfCheckCard(
                question = "这是一段很长的自检问题，用来验证在窄屏设备上会自然换行，不会把选项挤出卡片外，也不会遮挡按钮。",
                selected = SelfCheckOption.Found,
                onSelect = {},
                note = "",
            )
        }
    }
}
