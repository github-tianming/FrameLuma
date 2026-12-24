package com.gouying.app.brand.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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

/** 点评六维（固定顺序）。 */
val CRITIQUE_DIMENSIONS: List<String> = listOf(
    "构图",
    "光线",
    "色彩与影调",
    "对焦与清晰",
    "主题与叙事",
    "后期",
)

/** 缺失维度 / 离线无法判断时的如实标注（spec：不编造分数）。 */
const val CRITIQUE_NEEDS_CLOUD_OR_HUMAN: String = "需云端 AI 或人工判断"

/** 单个维度：score 为 null 表示离线无法判断，详见 note。 */
data class CritiqueDimension(
    val name: String,
    val score: Int?,
    val note: String? = null,
)

/** 一条「问题 → 怎么改」。 */
data class CritiqueFix(
    val problem: String,
    val howToFix: String,
)

/** 点评卡内容：总分、来源、六维、优点、改进建议、下一步。 */
data class CritiqueContent(
    val totalScore: Int,
    val sourceLabel: String,
    val dimensions: List<CritiqueDimension>,
    val strengths: List<String> = emptyList(),
    val fixes: List<CritiqueFix> = emptyList(),
    val nextStep: String? = null,
    val nextStepLabel: String = "下一步",
    val grade: String? = null,
)

fun clampCritiqueScore(score: Int): Int = score.coerceIn(0, 100)

/** 等级：≥80 优秀、≥70 良好、≥60 及格、其余待提升。 */
fun critiqueGrade(score: Int): String = when (val clamped = clampCritiqueScore(score)) {
    in 80..100 -> "优秀"
    in 70..79 -> "良好"
    in 60..69 -> "及格"
    else -> "待提升"
}

/**
 * 把任意输入整理为固定六维、固定顺序：
 * 缺失或 note 为空的维度标为「需云端 AI 或人工判断」，分数收敛到 0–100，忽略未知维度名。
 */
fun normalizeCritiqueDimensions(dimensions: List<CritiqueDimension>): List<CritiqueDimension> =
    CRITIQUE_DIMENSIONS.map { name ->
        val provided = dimensions.firstOrNull { it.name == name }
        if (provided == null || provided.score == null) {
            CritiqueDimension(
                name = name,
                score = null,
                note = provided?.note?.takeIf { it.isNotBlank() } ?: CRITIQUE_NEEDS_CLOUD_OR_HUMAN,
            )
        } else {
            CritiqueDimension(
                name = name,
                score = clampCritiqueScore(provided.score),
                note = provided.note,
            )
        }
    }

/**
 * AI 老法师点评卡（tasks 2.3）：总分 / 等级 / 来源 / 六维条 / 优点 / 问题→怎么改 / 下一步。
 *
 * - [isLoading] 或 [content] 为 null 时显示加载态（loadingMessage）；
 * - 来源必须由调用方如实传入（离线基础分 / 云端点评 / 人工），离线缺失维度显示
 *   [CRITIQUE_NEEDS_CLOUD_OR_HUMAN]，不编造分数；
 * - [onNextStep] 可点击跳转下一步练习，触控目标 ≥48dp。
 */
@Composable
fun CritiqueCard(
    content: CritiqueContent?,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    loadingMessage: String = "点评生成中…",
    onNextStep: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(GouyingRadius.Card)
    Column(
        modifier = modifier
            .testTag("critique_card")
            .fillMaxWidth()
            .clip(shape)
            .background(GouyingColors.Surface)
            .border(1.dp, GouyingColors.Line, shape)
            .padding(GouyingSpacing.Lg),
        verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "AI 老法师点评",
                style = MaterialTheme.typography.titleMedium,
                color = GouyingColors.Paper,
            )
            if (!isLoading && content != null) {
                Text(
                    text = content.sourceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = GouyingColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(start = GouyingSpacing.Md)
                        .weight(1f, fill = false)
                        .testTag("critique_source"),
                )
            }
        }

        if (isLoading || content == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("critique_loading")
                    .padding(vertical = GouyingSpacing.Xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Md),
            ) {
                // 静态进度环：不做循环动画 / 闪烁（spec「AI 取景层视觉克制」同样约束界面动效）
                Canvas(modifier = Modifier.size(32.dp)) {
                    val stroke = 3.dp.toPx()
                    val ringSize = Size(size.width - stroke, size.height - stroke)
                    val topLeft = Offset(stroke / 2f, stroke / 2f)
                    drawArc(
                        color = GouyingColors.Line,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = ringSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = GouyingColors.Guide,
                        startAngle = -90f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = ringSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
                Text(
                    text = loadingMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GouyingColors.Muted,
                )
            }
            return@Column
        }

        val score = clampCritiqueScore(content.totalScore)
        val grade = content.grade?.takeIf { it.isNotBlank() } ?: critiqueGrade(score)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Md),
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = score.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    color = GouyingColors.Paper,
                    modifier = Modifier.testTag("critique_total_score"),
                )
                Text(
                    text = "/100",
                    style = MaterialTheme.typography.labelMedium,
                    color = GouyingColors.Muted,
                    modifier = Modifier.padding(bottom = GouyingSpacing.Xs),
                )
            }
            Text(
                text = grade,
                style = MaterialTheme.typography.titleMedium,
                color = GouyingColors.Light,
                modifier = Modifier.testTag("critique_grade"),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm)) {
            normalizeCritiqueDimensions(content.dimensions).forEach { dimension ->
                CritiqueDimensionRow(dimension)
            }
        }

        if (content.strengths.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs)) {
                content.strengths.forEach { strength ->
                    Row(horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm)) {
                        Text(
                            text = "✓",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GouyingColors.Ok,
                        )
                        Text(
                            text = strength,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GouyingColors.Paper,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        content.fixes.forEach { fix ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(GouyingRadius.Pane))
                    .background(GouyingColors.SurfaceRaised)
                    .padding(GouyingSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm)) {
                    Text(
                        text = "问题",
                        style = MaterialTheme.typography.labelLarge,
                        color = GouyingColors.Warn,
                    )
                    Text(
                        text = fix.problem,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GouyingColors.Paper,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm)) {
                    Text(
                        text = "怎么改",
                        style = MaterialTheme.typography.labelLarge,
                        color = GouyingColors.Guide,
                    )
                    Text(
                        text = fix.howToFix,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GouyingColors.Paper,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (!content.nextStep.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .testTag("critique_next_step")
                    .fillMaxWidth()
                    .heightIn(min = GouyingSizes.MinTouchTarget)
                    .clip(RoundedCornerShape(GouyingRadius.Pill))
                    .background(GouyingColors.Guide.copy(alpha = 0.12f))
                    .border(1.dp, GouyingColors.Guide.copy(alpha = 0.4f), RoundedCornerShape(GouyingRadius.Pill))
                    .then(
                        if (onNextStep != null) {
                            Modifier.clickable(role = Role.Button, onClick = onNextStep)
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = GouyingSpacing.Lg, vertical = GouyingSpacing.Md),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "${content.nextStepLabel}：${content.nextStep} →",
                    style = MaterialTheme.typography.titleSmall,
                    color = GouyingColors.Guide,
                )
            }
        }
    }
}

@Composable
private fun CritiqueDimensionRow(dimension: CritiqueDimension) {
    val score = dimension.score?.coerceIn(0, 100)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("critique_dimension_${dimension.name}"),
        verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = dimension.name,
                style = MaterialTheme.typography.bodySmall,
                color = GouyingColors.Paper,
            )
            if (score != null) {
                Text(
                    text = score.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = GouyingColors.Paper,
                )
            } else {
                Text(
                    text = dimension.note?.takeIf { it.isNotBlank() } ?: CRITIQUE_NEEDS_CLOUD_OR_HUMAN,
                    style = MaterialTheme.typography.labelSmall,
                    color = GouyingColors.Muted,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(GouyingRadius.Pill))
                .background(GouyingColors.SurfaceRaised),
        ) {
            if (score != null) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(score / 100f)
                        .clip(RoundedCornerShape(GouyingRadius.Pill))
                        .background(GouyingColors.Light),
                )
            }
        }
    }
}

private val CritiquePreviewContent = CritiqueContent(
    totalScore = 82,
    sourceLabel = "离线基础分 71 · 云端点评 82 · 已按静物微调权重",
    dimensions = listOf(
        CritiqueDimension("构图", 88),
        CritiqueDimension("光线", 80),
        CritiqueDimension("色彩与影调", 85),
        CritiqueDimension("对焦与清晰", 84),
        CritiqueDimension("主题与叙事", 76),
        CritiqueDimension("后期", 74),
    ),
    strengths = listOf(
        "侧逆光勾出了杯沿高光，质感比正光好很多",
        "主体落在右下三分点，留白舒服，白平衡 8000K 的暖调很统一",
    ),
    fixes = listOf(
        CritiqueFix(
            problem = "背景招牌太抢戏，杯口有点被切到",
            howToFix = "右移半步换到纯色墙前，用 2x 压缩背景，镜头再低 5cm 让杯沿完整",
        ),
        CritiqueFix(
            problem = "高光略过曝",
            howToFix = "点测光对准杯身，EV 降 0.3 再拍一张对比",
        ),
    ),
    nextStep = "打开三分屏 · 辅助线课",
)

@Preview(name = "CritiqueCard · 完整点评", widthDp = 390, heightDp = 820, backgroundColor = 0xFF0E1014)
@Composable
private fun CritiqueCardFullPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            CritiqueCard(
                content = CritiquePreviewContent,
                onNextStep = {},
            )
        }
    }
}

@Preview(name = "CritiqueCard · 加载态", widthDp = 390, heightDp = 240, backgroundColor = 0xFF0E1014)
@Composable
private fun CritiqueCardLoadingPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            CritiqueCard(content = null, isLoading = true)
        }
    }
}

@Preview(name = "CritiqueCard · 离线缺维度 + 长文案", widthDp = 390, heightDp = 560, backgroundColor = 0xFF0E1014)
@Composable
private fun CritiqueCardOfflinePreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            CritiqueCard(
                content = CritiqueContent(
                    totalScore = 58,
                    sourceLabel = "离线基础分 58（仅本地计算，未联网）",
                    dimensions = listOf(
                        CritiqueDimension("构图", 66),
                        CritiqueDimension("光线", 54),
                        CritiqueDimension("色彩与影调", null),
                    ),
                    strengths = listOf(
                        "这是一条非常非常长的优点描述，用来验证在窄屏下文字会正常换行而不会被裁切，也不会把卡片撑出屏幕",
                    ),
                    fixes = emptyList(),
                    nextStep = null,
                ),
            )
        }
    }
}

@Preview(name = "CritiqueCard · 空内容", widthDp = 390, heightDp = 300, backgroundColor = 0xFF0E1014)
@Composable
private fun CritiqueCardEmptyPreview() {
    GouyingTheme {
        Box(
            modifier = Modifier
                .background(GouyingColors.Ink)
                .padding(GouyingSpacing.Lg),
        ) {
            CritiqueCard(
                content = CritiqueContent(
                    totalScore = 0,
                    sourceLabel = "",
                    dimensions = emptyList(),
                    strengths = emptyList(),
                    fixes = emptyList(),
                ),
            )
        }
    }
}
