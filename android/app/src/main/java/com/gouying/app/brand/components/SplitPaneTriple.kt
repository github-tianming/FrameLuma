package com.gouying.app.brand.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingRadius
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme

/** 三格数据来源徽标：模拟 / 实时必须如实标注。 */
enum class SplitPaneBadge(val label: String) {
    Simulated("模拟"),
    Live("实时"),
}

/** 三分屏排布：三列 / 三行切换。 */
enum class SplitPaneLayout(val label: String) {
    Columns("三列"),
    Rows("三行"),
}

/** 三分屏固定格数。 */
const val SPLIT_PANE_COUNT: Int = 3

/** 模拟脚注：最终以实时实拍为准。 */
const val SPLIT_PANE_SIMULATED_FOOTNOTE: String = "模拟为近似效果，最终以实时实拍为准"

/** 单格规格：参数标签 + 来源徽标 + 是否基准 + 画面内容。 */
data class SplitPaneSpec(
    val parameterLabel: String,
    val badge: SplitPaneBadge,
    val isBaseline: Boolean = false,
    val content: @Composable (Modifier) -> Unit,
)

/**
 * 三分屏实验台容器（tasks 2.3；spec「关键组件规范」）。
 *
 * - 三格等比例，可切三列 / 三行；
 * - 每格都有参数标签与「模拟 / 实时」徽标，基准格有「基准」角标；
 * - 底部固定显示模拟脚注（[footnote]）。
 *
 * 注意：本组件依赖有界高度（调用方传入 `Modifier.height(...)` 或在有界父容器中 `fillMaxSize()`），
 * 三格会按权重填满剩余空间。
 */
@Composable
fun SplitPaneTriple(
    specs: List<SplitPaneSpec>,
    modifier: Modifier = Modifier,
    layout: SplitPaneLayout = SplitPaneLayout.Columns,
    footnote: String? = SPLIT_PANE_SIMULATED_FOOTNOTE,
) {
    require(specs.size == SPLIT_PANE_COUNT) {
        "SplitPaneTriple 需要且仅需要 $SPLIT_PANE_COUNT 格，实际 ${specs.size} 格"
    }

    Column(
        modifier = modifier
            .testTag("split_pane_triple")
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
    ) {
        when (layout) {
            SplitPaneLayout.Columns -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("split_pane_columns"),
                    horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
                ) {
                    specs.forEachIndexed { index, spec ->
                        SplitPaneCell(
                            spec = spec,
                            index = index,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }

            SplitPaneLayout.Rows -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("split_pane_rows"),
                    verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
                ) {
                    specs.forEachIndexed { index, spec ->
                        SplitPaneCell(
                            spec = spec,
                            index = index,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    }
                }
            }
        }

        if (!footnote.isNullOrBlank()) {
            Text(
                text = footnote,
                style = MaterialTheme.typography.labelSmall,
                color = GouyingColors.Muted,
                modifier = Modifier.testTag("split_pane_footnote"),
            )
        }
    }
}

@Composable
private fun SplitPaneCell(
    spec: SplitPaneSpec,
    index: Int,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(GouyingRadius.Pane)
    val borderColor = if (spec.isBaseline) {
        GouyingColors.Light.copy(alpha = 0.55f)
    } else {
        GouyingColors.Line
    }

    Box(
        modifier = modifier
            .testTag("split_pane_$index")
            .clip(shape)
            .background(GouyingColors.SurfaceRaised)
            .border(1.dp, borderColor, shape),
    ) {
        spec.content(Modifier.matchParentSize())

        SplitPaneTag(
            text = spec.badge.label,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(GouyingSpacing.Sm)
                .testTag("split_pane_badge_$index"),
        )

        if (spec.isBaseline) {
            SplitPaneTag(
                text = "基准",
                highlight = true,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(GouyingSpacing.Sm)
                    .testTag("split_pane_baseline_$index"),
            )
        }

        Text(
            text = spec.parameterLabel,
            style = MaterialTheme.typography.labelLarge,
            color = GouyingColors.Paper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(GouyingColors.Scrim)
                .padding(horizontal = GouyingSpacing.Sm, vertical = GouyingSpacing.Xs)
                .testTag("split_pane_label_$index"),
        )
    }
}

@Composable
private fun SplitPaneTag(
    text: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
) {
    val shape = RoundedCornerShape(GouyingRadius.Pill)
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = if (highlight) GouyingColors.Ink else GouyingColors.Paper,
        maxLines = 1,
        modifier = modifier
            .clip(shape)
            .background(if (highlight) GouyingColors.Light else GouyingColors.Scrim)
            .border(1.dp, if (highlight) GouyingColors.Light else GouyingColors.Line, shape)
            .padding(horizontal = GouyingSpacing.Sm, vertical = 2.dp),
    )
}

@Composable
private fun PreviewPane(
    modifier: Modifier = Modifier,
    tint: Color = GouyingColors.SurfaceRaised,
) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                listOf(
                    tint.copy(alpha = 0.55f),
                    GouyingColors.Ink,
                ),
            ),
        ),
    )
}

@Preview(name = "SplitPaneTriple · 三列", widthDp = 390, heightDp = 380, backgroundColor = 0xFF0E1014)
@Composable
private fun SplitPaneTripleColumnsPreview() {
    GouyingTheme {
        SplitPaneTriple(
            specs = listOf(
                SplitPaneSpec("5500K · 标准", SplitPaneBadge.Simulated, isBaseline = true) { m ->
                    PreviewPane(m, Color(0xFF4A6B7A))
                },
                SplitPaneSpec("3200K · 偏冷", SplitPaneBadge.Simulated) { m ->
                    PreviewPane(m, Color(0xFF3D5C8A))
                },
                SplitPaneSpec("8000K · 偏暖", SplitPaneBadge.Live) { m ->
                    PreviewPane(m, Color(0xFF8A6A3D))
                },
            ),
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg)
                .height(360.dp),
        )
    }
}

@Preview(name = "SplitPaneTriple · 三行", widthDp = 390, heightDp = 460, backgroundColor = 0xFF0E1014)
@Composable
private fun SplitPaneTripleRowsPreview() {
    GouyingTheme {
        SplitPaneTriple(
            specs = listOf(
                SplitPaneSpec("ISO 100 · 基准", SplitPaneBadge.Live, isBaseline = true) { m ->
                    PreviewPane(m, Color(0xFF4A6B7A))
                },
                SplitPaneSpec("ISO 800", SplitPaneBadge.Live) { m ->
                    PreviewPane(m, Color(0xFF5C7A4A))
                },
                SplitPaneSpec("ISO 3200", SplitPaneBadge.Live) { m ->
                    PreviewPane(m, Color(0xFF7A4A4A))
                },
            ),
            layout = SplitPaneLayout.Rows,
            footnote = null,
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg)
                .height(420.dp),
        )
    }
}

@Preview(name = "SplitPaneTriple · 超长标签与空内容", widthDp = 390, heightDp = 320, backgroundColor = 0xFF0E1014)
@Composable
private fun SplitPaneTripleLongLabelPreview() {
    GouyingTheme {
        SplitPaneTriple(
            specs = listOf(
                SplitPaneSpec("很长的参数标签用来测试省略号与换行行为", SplitPaneBadge.Simulated, isBaseline = true) { },
                SplitPaneSpec("", SplitPaneBadge.Simulated) { },
                SplitPaneSpec("8000K", SplitPaneBadge.Live) { },
            ),
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg)
                .height(300.dp),
        )
    }
}
