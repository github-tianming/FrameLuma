package com.gouying.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.gouying.app.R

/** 首页骨架（tasks 1.4）；学习路径、今日任务与 7 天路径在 tasks 6.2 接入。 */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    ScaffoldScreen(
        title = stringResource(R.string.home_title),
        placeholder = stringResource(R.string.home_placeholder),
        screenTag = "screen_home",
        modifier = modifier,
    )
}
