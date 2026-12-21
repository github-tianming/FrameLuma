package com.gouying.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.gouying.app.R

/** AI 相机骨架（tasks 1.4）；内置相机与实时指导层在 tasks 13 接入。 */
@Composable
fun AiCameraScreen(modifier: Modifier = Modifier) {
    ScaffoldScreen(
        title = stringResource(R.string.ai_camera_title),
        placeholder = stringResource(R.string.ai_camera_placeholder),
        screenTag = "screen_ai_camera",
        modifier = modifier,
    )
}
