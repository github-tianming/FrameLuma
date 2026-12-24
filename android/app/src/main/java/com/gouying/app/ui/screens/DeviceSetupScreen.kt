package com.gouying.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.gouying.app.device.DeviceIdentity
import com.gouying.app.device.DeviceProfile
import com.gouying.app.device.DeviceProfileCatalog
import com.gouying.app.device.DeviceSetupBranch
import com.gouying.app.device.DeviceSetupDraft
import com.gouying.app.device.DeviceSetupQuestion
import com.gouying.app.device.DeviceSetupRecord
import com.gouying.app.device.GENERIC_BRAND_OPTIONS
import com.gouying.app.device.GenericDeviceAnswers
import com.gouying.app.device.branchFor

/**
 * 首启设备识别与三问向导（tasks 3.6）。
 *
 * - 命中一加 11 精编档案：提示「已为一加 11 编排课程」+ 档案徽标「一加 11 · 精编课程已适配」，
 *   点「开始学习」即写入 [DeviceSetupRecord.curatedOnePlus11]。
 * - 其它机型：三问向导（品牌 / 是否支持专业模式 / 是否有 2x 镜头），完成后生成通用档案记录。
 *
 * 结果由调用方写入 [com.gouying.app.device.DeviceSetupStore]；「我的 → 重新运行设备自检」用
 * [existingRecord] 预填并可取消返回。
 */
@Composable
fun DeviceSetupScreen(
    identity: DeviceIdentity,
    catalog: DeviceProfileCatalog,
    onComplete: (DeviceSetupRecord) -> Unit,
    modifier: Modifier = Modifier,
    existingRecord: DeviceSetupRecord? = null,
    onCancel: (() -> Unit)? = null,
) {
    val branch = remember(identity, catalog) { catalog.branchFor(identity) }
    var draft by remember(branch, existingRecord) { mutableStateOf(DeviceSetupDraft.fromRecord(existingRecord)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GouyingColors.Ink)
            .testTag("screen_device_setup")
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = GouyingSpacing.Xl, vertical = GouyingSpacing.Xl),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.device_setup_title),
                style = MaterialTheme.typography.titleMedium,
                color = GouyingColors.Paper,
                modifier = Modifier
                    .weight(1f)
                    .testTag("device_setup_screen_title"),
            )
            if (onCancel != null) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .heightIn(min = GouyingSizes.MinTouchTarget)
                        .testTag("device_setup_cancel"),
                ) {
                    Text(text = stringResource(R.string.device_setup_cancel), color = GouyingColors.Muted)
                }
            }
        }
        Spacer(modifier = Modifier.height(GouyingSpacing.Xl))
        when (branch) {
            is DeviceSetupBranch.Curated -> CuratedConfirmation(profile = branch.profile, onComplete = onComplete)
            DeviceSetupBranch.Wizard -> WizardContent(
                draft = draft,
                onDraftChange = { draft = it },
                onComplete = onComplete,
                showRestart = existingRecord != null,
                onRestart = { draft = DeviceSetupDraft() },
            )
        }
    }
}

@Composable
private fun CuratedConfirmation(
    profile: DeviceProfile,
    onComplete: (DeviceSetupRecord) -> Unit,
) {
    Text(
        text = stringResource(R.string.device_setup_curated_headline, profile.marketingName),
        style = MaterialTheme.typography.headlineMedium,
        color = GouyingColors.Paper,
        modifier = Modifier.testTag("device_setup_headline"),
    )
    Spacer(modifier = Modifier.height(GouyingSpacing.Md))
    Text(
        text = profile.displayName,
        style = MaterialTheme.typography.titleSmall,
        color = GouyingColors.Light,
        modifier = Modifier.testTag("device_setup_curated_badge"),
    )
    Spacer(modifier = Modifier.height(GouyingSpacing.Md))
    Text(
        text = stringResource(R.string.device_setup_curated_body),
        style = MaterialTheme.typography.bodyMedium,
        color = GouyingColors.Muted,
    )
    Spacer(modifier = Modifier.height(GouyingSpacing.Xl))
    PrimaryActionButton(
        text = stringResource(R.string.device_setup_start),
        tag = "device_setup_confirm",
        onClick = { onComplete(DeviceSetupRecord.curatedOnePlus11()) },
    )
}

@Composable
private fun WizardContent(
    draft: DeviceSetupDraft,
    onDraftChange: (DeviceSetupDraft) -> Unit,
    onComplete: (DeviceSetupRecord) -> Unit,
    showRestart: Boolean = false,
    onRestart: (() -> Unit)? = null,
) {
    val question = draft.currentQuestion
    if (question == null) {
        val answers = draft.toAnswers()
        if (answers != null) {
            WizardResult(answers = answers, onComplete = onComplete)
            if (showRestart && onRestart != null) {
                Spacer(modifier = Modifier.height(GouyingSpacing.Md))
                TextButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .heightIn(min = GouyingSizes.MinTouchTarget)
                        .testTag("device_setup_restart"),
                ) {
                    Text(text = stringResource(R.string.device_setup_restart), color = GouyingColors.Muted)
                }
            }
        }
        return
    }

    Text(
        text = stringResource(R.string.device_setup_progress, draft.answeredCount + 1, DeviceSetupQuestion.entries.size),
        style = MaterialTheme.typography.labelMedium,
        color = GouyingColors.Guide,
        modifier = Modifier.testTag("device_setup_progress"),
    )
    Spacer(modifier = Modifier.height(GouyingSpacing.Sm))
    val questionText = when (question) {
        DeviceSetupQuestion.BRAND -> stringResource(R.string.device_setup_brand_question)
        DeviceSetupQuestion.PRO_MODE -> stringResource(R.string.device_setup_pro_mode_question)
        DeviceSetupQuestion.TELEPHOTO_2X -> stringResource(R.string.device_setup_telephoto_question)
    }
    Text(
        text = questionText,
        style = MaterialTheme.typography.titleLarge,
        color = GouyingColors.Paper,
        modifier = Modifier.testTag("device_setup_question"),
    )
    Spacer(modifier = Modifier.height(GouyingSpacing.Lg))

    when (question) {
        DeviceSetupQuestion.BRAND -> {
            GENERIC_BRAND_OPTIONS.forEachIndexed { index, option ->
                OptionButton(
                    text = option,
                    tag = "device_setup_option_$index",
                    onClick = { onDraftChange(draft.answerBrand(option)) },
                )
                Spacer(modifier = Modifier.height(GouyingSpacing.Sm))
            }
        }
        DeviceSetupQuestion.PRO_MODE -> {
            val options = listOf(
                stringResource(R.string.device_setup_option_yes) to true,
                stringResource(R.string.device_setup_option_no) to false,
            )
            options.forEachIndexed { index, (label, value) ->
                OptionButton(
                    text = label,
                    tag = "device_setup_option_$index",
                    onClick = { onDraftChange(draft.answerProMode(value)) },
                )
                Spacer(modifier = Modifier.height(GouyingSpacing.Sm))
            }
        }
        DeviceSetupQuestion.TELEPHOTO_2X -> {
            val options = listOf(
                stringResource(R.string.device_setup_option_yes) to true,
                stringResource(R.string.device_setup_option_no) to false,
            )
            options.forEachIndexed { index, (label, value) ->
                OptionButton(
                    text = label,
                    tag = "device_setup_option_$index",
                    onClick = { onDraftChange(draft.answerTelephoto2x(value)) },
                )
                Spacer(modifier = Modifier.height(GouyingSpacing.Sm))
            }
        }
    }

    if (draft.answeredCount > 0) {
        Spacer(modifier = Modifier.height(GouyingSpacing.Md))
        TextButton(
            onClick = { onDraftChange(draft.back()) },
            modifier = Modifier
                .heightIn(min = GouyingSizes.MinTouchTarget)
                .testTag("device_setup_back"),
        ) {
            Text(text = stringResource(R.string.device_setup_prev), color = GouyingColors.Muted)
        }
    }
}

@Composable
private fun WizardResult(
    answers: GenericDeviceAnswers,
    onComplete: (DeviceSetupRecord) -> Unit,
) {
    Text(
        text = stringResource(R.string.device_setup_generic_headline, answers.brand),
        style = MaterialTheme.typography.headlineMedium,
        color = GouyingColors.Paper,
        modifier = Modifier.testTag("device_setup_result_headline"),
    )
    Spacer(modifier = Modifier.height(GouyingSpacing.Md))
    val yes = stringResource(R.string.device_setup_option_yes)
    val no = stringResource(R.string.device_setup_option_no)
    Text(
        text = stringResource(
            R.string.device_setup_generic_summary,
            answers.brand,
            if (answers.hasProMode) yes else no,
            if (answers.hasTelephoto2x) yes else no,
        ),
        style = MaterialTheme.typography.titleSmall,
        color = GouyingColors.Light,
        modifier = Modifier.testTag("device_setup_result_summary"),
    )
    Spacer(modifier = Modifier.height(GouyingSpacing.Md))
    Text(
        text = stringResource(R.string.device_setup_generic_body),
        style = MaterialTheme.typography.bodyMedium,
        color = GouyingColors.Muted,
    )
    Spacer(modifier = Modifier.height(GouyingSpacing.Xl))
    PrimaryActionButton(
        text = stringResource(R.string.device_setup_generic_finish),
        tag = "device_setup_confirm",
        onClick = { onComplete(DeviceSetupRecord.fromWizard(answers)) },
    )
}

@Composable
private fun OptionButton(
    text: String,
    tag: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = GouyingSizes.MinTouchTarget)
            .testTag(tag),
        shape = RoundedCornerShape(GouyingRadius.Button),
        border = BorderStroke(1.dp, GouyingColors.Line),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = GouyingColors.Surface,
            contentColor = GouyingColors.Paper,
        ),
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun PrimaryActionButton(
    text: String,
    tag: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = GouyingSizes.MinTouchTarget)
            .testTag(tag),
        shape = RoundedCornerShape(GouyingRadius.Button),
        colors = ButtonDefaults.buttonColors(
            containerColor = GouyingColors.Light,
            contentColor = GouyingColors.Ink,
        ),
    ) {
        Text(text = text, style = MaterialTheme.typography.titleSmall)
    }
}
