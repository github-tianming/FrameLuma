package com.gouying.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gouying.app.R
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingRadius
import com.gouying.app.brand.GouyingSizes
import com.gouying.app.brand.GouyingSpacing

/**
 * 「我的」页（tasks 1.4 骨架 + 2.4 关于入口 + 3.5 / 3.6 设备档案与重跑自检入口）；
 * 数据去向、BYOK 设置与清除数据在 tasks 4 / 15 接入。
 */
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    onOpenAbout: () -> Unit = {},
    onOpenDeviceProfile: () -> Unit = {},
    onRerunDeviceSetup: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_profile")
            .padding(horizontal = GouyingSpacing.Xl),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.profile_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(GouyingSpacing.Md))
        Text(
            text = stringResource(R.string.profile_placeholder),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(GouyingSpacing.Xxl))
        ProfileActionButton(
            text = stringResource(R.string.device_profile_entry),
            tag = "profile_device_entry",
            onClick = onOpenDeviceProfile,
        )
        Spacer(modifier = Modifier.height(GouyingSpacing.Md))
        ProfileActionButton(
            text = stringResource(R.string.device_rerun_setup_entry),
            tag = "profile_rerun_device_setup",
            onClick = onRerunDeviceSetup,
        )
        Spacer(modifier = Modifier.height(GouyingSpacing.Md))
        ProfileActionButton(
            text = stringResource(R.string.about_open),
            tag = "profile_about_entry",
            onClick = onOpenAbout,
        )
    }
}

@Composable
private fun ProfileActionButton(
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
        colors = ButtonDefaults.outlinedButtonColors(contentColor = GouyingColors.Light),
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}
