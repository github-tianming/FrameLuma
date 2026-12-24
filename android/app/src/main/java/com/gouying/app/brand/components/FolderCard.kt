package com.gouying.app.brand.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
 * 练习文件夹卡（tasks 2.3 / spec「关键组件规范」）：标题 + 统计信息 + 变量标签。
 * 练习页的完整文件夹视图由 tasks 11.5 组织；本组件只负责统一的卡片外观与触控高度。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FolderCard(
    title: String,
    meta: String,
    modifier: Modifier = Modifier,
    tags: List<String> = emptyList(),
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(GouyingRadius.Card)
    Column(
        modifier = modifier
            .testTag("folder_card")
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
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = GouyingColors.Paper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = meta,
            style = MaterialTheme.typography.labelLarge,
            color = GouyingColors.Muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (tags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs),
            ) {
                tags.forEach { tag -> ModeBadge(text = tag) }
            }
        }
    }
}

@Preview(name = "FolderCard · 默认", widthDp = 390, heightDp = 160, backgroundColor = 0xFF0E1014)
@Composable
private fun FolderCardPreview() {
    GouyingTheme {
        Column(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            FolderCard(
                title = "楼下的咖啡杯",
                meta = "6 张 · 平均 79 分 · 最近 2 小时前",
                tags = listOf("白平衡 × 4", "侧光"),
                onClick = {},
            )
        }
    }
}

@Preview(name = "FolderCard · 长标题 + 空标签", widthDp = 390, heightDp = 160, backgroundColor = 0xFF0E1014)
@Composable
private fun FolderCardLongPreview() {
    GouyingTheme {
        Column(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            FolderCard(
                title = "一个非常非常长的练习文件夹标题应该被截断而不是换行",
                meta = "0 张 · 还没有照片，去拍第一张吧",
                tags = emptyList(),
            )
        }
    }
}
