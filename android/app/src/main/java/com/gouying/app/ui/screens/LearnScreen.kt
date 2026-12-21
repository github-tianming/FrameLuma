package com.gouying.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.gouying.app.R

/** 课程页骨架（tasks 1.4）；模块与课时列表在 tasks 6.3 接入。 */
@Composable
fun LearnScreen(modifier: Modifier = Modifier) {
    ScaffoldScreen(
        title = stringResource(R.string.learn_title),
        placeholder = stringResource(R.string.learn_placeholder),
        screenTag = "screen_learn",
        modifier = modifier,
    )
}
