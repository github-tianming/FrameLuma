package com.gouying.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gouying.app.R
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingRadius
import com.gouying.app.brand.GouyingSizes
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.device.CameraCapabilityProbe
import com.gouying.app.device.CameraProbeSnapshot
import com.gouying.app.device.CapabilityFormat
import com.gouying.app.device.DeviceCapabilityResolver
import com.gouying.app.device.DeviceIdentity
import com.gouying.app.device.DeviceProfileCatalog
import com.gouying.app.device.GenericDeviceAnswers
import com.gouying.app.device.LessonAvailability
import com.gouying.app.device.LessonAvailabilityResolver
import com.gouying.app.device.LessonVisibility
import com.gouying.app.device.ProbeStatus
import com.gouying.app.device.ResolvedCapabilities

/**
 * 设备档案与能力页（tasks 3.3–3.5 的可视化验收面）：
 * 展示档案名、运行时探测状态与参数范围、能力概览（RAW / 手动曝光 / 长曝光 / 超广角 / 2x 长焦…）、
 * 镜头等效焦距、支持的特色模式，以及按设备能力降级的课程列表
 * （缺模式：「你的机型暂无此模式，可看原理与替代方案」；无手动参数：「本机不支持手动参数」）。
 */
@Composable
fun DeviceProfileScreen(
    identity: DeviceIdentity,
    catalog: DeviceProfileCatalog,
    answers: GenericDeviceAnswers?,
    probe: CameraCapabilityProbe,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    resolver: DeviceCapabilityResolver = remember { DeviceCapabilityResolver() },
    lessonResolver: LessonAvailabilityResolver = remember { LessonAvailabilityResolver() },
) {
    val profile = remember(identity, catalog, answers) { catalog.profileFor(identity, answers) }
    val snapshot by produceState<CameraProbeSnapshot?>(initialValue = null, profile.id) {
        value = probe.probe()
    }
    val loaded = snapshot
    val resolved = loaded?.let { remember(it, profile, answers) { resolver.resolve(profile, it, answers) } }
    val lessons = resolved?.let { remember(it) { lessonResolver.resolveAll(it) } } ?: emptyList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GouyingColors.Ink)
            .testTag("screen_device_profile")
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = GouyingSpacing.Xl, vertical = GouyingSpacing.Lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier
                    .heightIn(min = GouyingSizes.MinTouchTarget)
                    .testTag("device_profile_back"),
            ) {
                Text(text = stringResource(R.string.device_profile_back), color = GouyingColors.Guide)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.device_profile_title),
                style = MaterialTheme.typography.titleMedium,
                color = GouyingColors.Paper,
            )
        }
        Spacer(modifier = Modifier.height(GouyingSpacing.Md))

        Text(
            text = profile.displayName,
            style = MaterialTheme.typography.headlineMedium,
            color = GouyingColors.Paper,
            modifier = Modifier.testTag("device_profile_name"),
        )
        Spacer(modifier = Modifier.height(GouyingSpacing.Xs))
        Text(
            text = profile.tagline,
            style = MaterialTheme.typography.bodyMedium,
            color = GouyingColors.Muted,
        )
        Spacer(modifier = Modifier.height(GouyingSpacing.Lg))

        // ── 探测状态与参数范围 ──────────────────────────────────────────
        SectionCard {
            val statusText = when {
                resolved == null -> stringResource(R.string.device_profile_probing)
                resolved.probeStatus == ProbeStatus.PROBED -> stringResource(R.string.device_profile_probe_probed)
                else -> stringResource(R.string.device_profile_probe_failed)
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleSmall,
                color = if (resolved?.probeStatus == ProbeStatus.PROBED) GouyingColors.Guide else GouyingColors.Muted,
                modifier = Modifier.testTag("device_profile_probe_status"),
            )
            if (resolved?.probeMessage != null) {
                Spacer(modifier = Modifier.height(GouyingSpacing.Xs))
                Text(
                    text = resolved.probeMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GouyingColors.Warn,
                    modifier = Modifier.testTag("device_profile_probe_notice"),
                )
            }
            Spacer(modifier = Modifier.height(GouyingSpacing.Md))
            Text(
                text = stringResource(R.string.device_profile_ranges),
                style = MaterialTheme.typography.titleSmall,
                color = GouyingColors.Paper,
            )
            Spacer(modifier = Modifier.height(GouyingSpacing.Sm))
            CapabilityLine(
                label = stringResource(R.string.device_profile_iso),
                value = CapabilityFormat.isoRange(resolved?.isoRange),
                tag = "device_profile_iso",
            )
            CapabilityLine(
                label = stringResource(R.string.device_profile_exposure),
                value = CapabilityFormat.exposureRange(resolved?.exposureTimeRangeNs),
                tag = "device_profile_exposure",
            )
            CapabilityLine(
                label = stringResource(R.string.device_profile_ev),
                value = CapabilityFormat.evRange(resolved?.evRange, resolved?.evStep),
                tag = "device_profile_ev",
            )
            CapabilityLine(
                label = stringResource(R.string.device_profile_zoom),
                value = CapabilityFormat.zoom(resolved?.maxDigitalZoom),
                tag = "device_profile_zoom",
            )
        }

        Spacer(modifier = Modifier.height(GouyingSpacing.Lg))

        // ── 能力概览 ────────────────────────────────────────────────────
        SectionCard {
            Text(
                text = stringResource(R.string.device_profile_capabilities),
                style = MaterialTheme.typography.titleSmall,
                color = GouyingColors.Paper,
            )
            Spacer(modifier = Modifier.height(GouyingSpacing.Sm))
            if (resolved != null) {
                CapabilityToggle(label = stringResource(R.string.device_profile_cap_raw), supported = resolved.supportsRaw, tag = "device_profile_cap_raw")
                CapabilityToggle(label = stringResource(R.string.device_profile_cap_pro_mode), supported = resolved.supportsProMode, tag = "device_profile_cap_pro_mode")
                CapabilityToggle(label = stringResource(R.string.device_profile_cap_manual_exposure), supported = resolved.supportsManualExposure, tag = "device_profile_cap_manual_exposure")
                CapabilityToggle(label = stringResource(R.string.device_profile_cap_long_exposure), supported = resolved.supportsLongExposure, tag = "device_profile_cap_long_exposure")
                CapabilityToggle(label = stringResource(R.string.device_profile_cap_ultra_wide), supported = resolved.hasUltraWide, tag = "device_profile_cap_ultra_wide")
                CapabilityToggle(label = stringResource(R.string.device_profile_cap_telephoto), supported = resolved.hasTelephoto2x, tag = "device_profile_cap_telephoto")
                CapabilityToggle(label = stringResource(R.string.device_profile_cap_flash), supported = resolved.hasFlash, tag = "device_profile_cap_flash")
            } else {
                Text(
                    text = stringResource(R.string.device_profile_probing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GouyingColors.Muted,
                )
            }
        }

        Spacer(modifier = Modifier.height(GouyingSpacing.Lg))

        // ── 镜头等效焦距 ────────────────────────────────────────────────
        SectionCard {
            Text(
                text = stringResource(R.string.device_profile_lenses),
                style = MaterialTheme.typography.titleSmall,
                color = GouyingColors.Paper,
            )
            Spacer(modifier = Modifier.height(GouyingSpacing.Sm))
            val lenses = resolved?.lensFocalEquivalents.orEmpty()
            if (lenses.isEmpty()) {
                Text(
                    text = stringResource(R.string.device_profile_lenses_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GouyingColors.Muted,
                )
            } else {
                lenses.forEachIndexed { index, lens ->
                    val verifiedSuffix = if (lens.verified) "" else "（${stringResource(R.string.device_profile_unverified)}）"
                    Text(
                        text = lens.label + verifiedSuffix,
                        style = MaterialTheme.typography.bodyLarge,
                        color = GouyingColors.Paper,
                        modifier = Modifier
                            .padding(vertical = GouyingSpacing.Xs)
                            .testTag("device_profile_lens_$index"),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(GouyingSpacing.Lg))

        // ── 特色模式 ────────────────────────────────────────────────────
        SectionCard {
            Text(
                text = stringResource(R.string.device_profile_modes),
                style = MaterialTheme.typography.titleSmall,
                color = GouyingColors.Paper,
            )
            Spacer(modifier = Modifier.height(GouyingSpacing.Sm))
            val modes = resolved?.specialModes?.joinToString(" · ") { it.label }.orEmpty()
            Text(
                text = modes.ifEmpty { stringResource(R.string.device_profile_modes_empty) },
                style = MaterialTheme.typography.bodyMedium,
                color = GouyingColors.Muted,
                modifier = Modifier.testTag("device_profile_modes"),
            )
        }

        Spacer(modifier = Modifier.height(GouyingSpacing.Lg))

        // ── 课程适配（降级文案）────────────────────────────────────────
        SectionCard {
            Text(
                text = stringResource(R.string.device_profile_lessons),
                style = MaterialTheme.typography.titleSmall,
                color = GouyingColors.Paper,
            )
            Spacer(modifier = Modifier.height(GouyingSpacing.Sm))
            if (lessons.isEmpty()) {
                Text(
                    text = stringResource(R.string.device_profile_probing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GouyingColors.Muted,
                )
            } else {
                lessons.forEach { lesson -> LessonRow(lesson = lesson) }
            }
        }
        Spacer(modifier = Modifier.height(GouyingSpacing.Xxl))
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(GouyingColors.Surface, RoundedCornerShape(GouyingRadius.Card))
            .padding(GouyingSpacing.Lg),
    ) {
        content()
    }
}

@Composable
private fun CapabilityLine(label: String, value: String, tag: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = GouyingSpacing.Xs)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = GouyingColors.Muted,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = GouyingColors.Paper,
        )
    }
}

@Composable
private fun CapabilityToggle(label: String, supported: Boolean, tag: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = GouyingSpacing.Xs)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = GouyingColors.Muted,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(if (supported) R.string.device_profile_supports else R.string.device_profile_not_supports),
            style = MaterialTheme.typography.bodyMedium,
            color = if (supported) GouyingColors.Ok else GouyingColors.Muted,
        )
    }
}

@Composable
private fun LessonRow(lesson: LessonAvailability) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = GouyingSpacing.Sm)
            .testTag("device_profile_lesson_${lesson.lessonId}"),
    ) {
        Text(
            text = "${lesson.lessonId} ${lesson.title}",
            style = MaterialTheme.typography.bodyLarge,
            color = GouyingColors.Paper,
        )
        val (statusText, statusColor) = when (lesson.visibility) {
            LessonVisibility.FULL -> stringResource(R.string.device_profile_lesson_full) to GouyingColors.Ok
            LessonVisibility.DEGRADED_READ_ONLY -> (lesson.notice ?: "") to GouyingColors.Light
            LessonVisibility.NOT_PROVIDED -> (lesson.notice ?: "") to GouyingColors.Muted
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodyMedium,
            color = statusColor,
        )
        if (lesson.visibility == LessonVisibility.DEGRADED_READ_ONLY && lesson.alternative != null) {
            Text(
                text = "替代方案：${lesson.alternative}",
                style = MaterialTheme.typography.bodyMedium,
                color = GouyingColors.Muted,
            )
        }
    }
}
