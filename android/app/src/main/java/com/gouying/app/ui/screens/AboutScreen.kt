package com.gouying.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gouying.app.R
import com.gouying.app.brand.GouyingColors
import com.gouying.app.brand.GouyingSizes
import com.gouying.app.brand.GouyingSpacing
import com.gouying.app.brand.GouyingTheme

/**
 * 关于构影（tasks 2.4）：展示主标志、口号「构图有章，光影有法」与版本信息。
 *
 * 主标志位图由 `design/brand/gouying-logo.svg` 以透明底渲染为 `drawable-nodpi/gouying_logo.png`，
 * 同一份 SVG 源文件同时放在 `assets/brand/gouying-logo.svg`。
 */
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "0.1.0"
    }

    Column(
        modifier = modifier
            .testTag("screen_about")
            .fillMaxSize()
            .background(GouyingColors.Ink)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = GouyingSpacing.Xl, vertical = GouyingSpacing.Lg),
        verticalArrangement = Arrangement.spacedBy(GouyingSpacing.Lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(GouyingSpacing.Sm),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .testTag("about_back")
                    .size(GouyingSizes.MinTouchTarget),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.about_back),
                    tint = GouyingColors.Paper,
                )
            }
            Text(
                text = stringResource(R.string.about_title),
                style = MaterialTheme.typography.titleLarge,
                color = GouyingColors.Paper,
            )
        }

        Image(
            painter = painterResource(R.drawable.gouying_logo),
            contentDescription = stringResource(R.string.about_logo_description),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1200f / 440f)
                .testTag("about_logo"),
            contentScale = ContentScale.Fit,
        )

        Text(
            text = stringResource(R.string.about_slogan),
            style = MaterialTheme.typography.headlineMedium,
            color = GouyingColors.Paper,
            modifier = Modifier.testTag("about_slogan"),
        )
        Text(
            text = stringResource(R.string.about_subtitle),
            style = MaterialTheme.typography.labelLarge,
            color = GouyingColors.Muted,
        )

        HorizontalDivider(color = GouyingColors.Line)

        Text(
            text = stringResource(R.string.about_body_1),
            style = MaterialTheme.typography.bodyMedium,
            color = GouyingColors.Paper,
        )
        Text(
            text = stringResource(R.string.about_body_2),
            style = MaterialTheme.typography.bodyMedium,
            color = GouyingColors.Paper,
        )
        Text(
            text = stringResource(R.string.about_body_3),
            style = MaterialTheme.typography.bodyMedium,
            color = GouyingColors.Paper,
        )
        Text(
            text = stringResource(R.string.about_version, versionName),
            style = MaterialTheme.typography.labelLarge,
            color = GouyingColors.Muted,
            modifier = Modifier.testTag("about_version"),
        )
        Text(
            text = stringResource(R.string.about_logo_asset),
            style = MaterialTheme.typography.labelSmall,
            color = GouyingColors.Muted,
        )
        Text(
            text = "构影 GOUYING",
            style = MaterialTheme.typography.labelSmall,
            color = GouyingColors.Muted,
        )
    }
}

@Preview(name = "关于构影", widthDp = 390, heightDp = 844, backgroundColor = 0xFF0E1014)
@Composable
private fun AboutScreenPreview() {
    GouyingTheme {
        AboutScreen(onBack = {})
    }
}
