package com.gouying.app.brand.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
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

/**
 * 模式标签（tasks 2.3 / spec「关键组件规范」）：模式图鉴与拍摄模式入口使用的小胶囊。
 * [highlighted] 为 true 时用琥珀底强调当前模式；其余为抬升面板色。
 */
@Composable
fun ModeBadge(
    text: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val shape = RoundedCornerShape(GouyingRadius.Pill)
    Box(
        modifier = modifier
            .testTag("mode_badge")
            .clip(shape)
            .background(if (highlighted) GouyingColors.Light else GouyingColors.SurfaceRaised)
            .border(1.dp, if (highlighted) GouyingColors.Light else GouyingColors.Line, shape)
            .padding(horizontal = GouyingSpacing.Md, vertical = GouyingSpacing.Xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (highlighted) GouyingColors.Ink else GouyingColors.Paper,
            maxLines = 1,
        )
    }
}

@Preview(name = "ModeBadge · 普通 / 高亮 / 空", widthDp = 320, heightDp = 100, backgroundColor = 0xFF0E1014)
@Composable
private fun ModeBadgePreview() {
    GouyingTheme {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(GouyingSpacing.Sm),
        ) {
            ModeBadge(text = "专业模式")
            ModeBadge(text = "人像", highlighted = true)
            ModeBadge(text = "长曝光")
            ModeBadge(text = "")
        }
    }
}
