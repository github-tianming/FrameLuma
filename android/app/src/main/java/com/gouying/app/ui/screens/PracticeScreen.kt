package com.gouying.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.gouying.app.R

/** 练习页骨架（tasks 1.4）；主题文件夹、对照与点评在后续任务接入。 */
@Composable
fun PracticeScreen(modifier: Modifier = Modifier) {
    ScaffoldScreen(
        title = stringResource(R.string.practice_title),
        placeholder = stringResource(R.string.practice_placeholder),
        screenTag = "screen_practice",
        modifier = modifier,
    )
}
