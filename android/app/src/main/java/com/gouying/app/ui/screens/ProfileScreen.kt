package com.gouying.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.gouying.app.R

/** 「我的」页骨架（tasks 1.4）；数据去向、BYOK 设置与清除数据在 tasks 4 / 15 接入。 */
@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    ScaffoldScreen(
        title = stringResource(R.string.profile_title),
        placeholder = stringResource(R.string.profile_placeholder),
        screenTag = "screen_profile",
        modifier = modifier,
    )
}
