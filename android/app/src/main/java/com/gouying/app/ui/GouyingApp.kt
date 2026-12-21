package com.gouying.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gouying.app.R
import com.gouying.app.ui.theme.GouyingInk
import com.gouying.app.ui.theme.GouyingLightEnd
import com.gouying.app.ui.theme.GouyingLightStart
import com.gouying.app.ui.theme.GouyingMuted
import com.gouying.app.ui.theme.GouyingSurface

/**
 * 应用外壳：Scaffold + 五入口底部导航（tasks 1.4）。
 * 中央 AI 相机入口为圆形高亮按钮（design.md 决策 10 的视觉语言）。
 */
@Composable
fun GouyingApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: GouyingStartDestination.route

    Scaffold(
        containerColor = GouyingInk,
        bottomBar = {
            GouyingBottomBar(
                currentRoute = currentRoute,
                onSelect = { destination -> navController.navigateToGouyingTab(destination) },
            )
        },
    ) { innerPadding ->
        GouyingNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
private fun GouyingBottomBar(
    currentRoute: String,
    onSelect: (AppDestination) -> Unit,
) {
    val aiCameraLabel = stringResource(R.string.tab_ai_camera)
    NavigationBar(
        containerColor = GouyingSurface,
        tonalElevation = 0.dp,
    ) {
        GouyingBottomBarOrder.forEach { destination ->
            val selected = currentRoute == destination.route
            if (destination is AppDestination.AiCamera) {
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(destination) },
                    icon = {
                        Box(
                            modifier = Modifier
                                .offset(y = (-6).dp)
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(GouyingLightStart, GouyingLightEnd)))
                                .semantics { contentDescription = aiCameraLabel },
                            contentAlignment = Alignment.Center,
                        ) {
                            // 「镜头」圆环，与标识同源；tasks 2.3 接入正式图标后替换
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .border(2.5.dp, GouyingInk, CircleShape),
                            )
                        }
                    },
                    label = null,
                    colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent),
                    modifier = Modifier.testTag(destination.testTag),
                )
            } else {
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(destination) },
                    icon = {
                        Icon(
                            imageVector = destination.navigationIcon(),
                            contentDescription = null,
                        )
                    },
                    label = { Text(text = stringResource(destination.labelRes)) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GouyingLightStart,
                        selectedTextColor = GouyingLightStart,
                        indicatorColor = GouyingSurface,
                        unselectedIconColor = GouyingMuted,
                        unselectedTextColor = GouyingMuted,
                    ),
                    modifier = Modifier.testTag(destination.testTag),
                )
            }
        }
    }
}

private fun AppDestination.navigationIcon(): ImageVector = when (this) {
    AppDestination.Home -> Icons.Filled.Home
    AppDestination.Learn -> Icons.AutoMirrored.Filled.List
    AppDestination.Practice -> Icons.Filled.Edit
    AppDestination.Profile -> Icons.Filled.Person
    AppDestination.AiCamera -> error("AI 相机入口使用圆形高亮按钮，不走常规图标")
}
