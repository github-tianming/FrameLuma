package com.gouying.app.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.gouying.app.R
import com.gouying.app.ui.screens.AiCameraScreen
import com.gouying.app.ui.screens.HomeScreen
import com.gouying.app.ui.screens.LearnScreen
import com.gouying.app.ui.screens.PracticeScreen
import com.gouying.app.ui.screens.ProfileScreen

/**
 * 五个一级入口（tasks 1.4）。
 *
 * [route] 是 Navigation Compose 的路由键，[testTag] 用于 UI 测试定位；
 * [GouyingBottomBarOrder] 的顺序即底部导航从左到右的顺序（第 3 项 AI 相机为圆形高亮按钮）。
 * 修改此表须同步更新结构快照 `src/test/resources/snapshots/nav_graph.txt`。
 */
sealed interface AppDestination {
    val route: String
    @get:StringRes val labelRes: Int
    val testTag: String

    data object Home : AppDestination {
        override val route: String = "home"
        override val labelRes: Int = R.string.tab_home
        override val testTag: String = "tab_home"
    }

    data object Learn : AppDestination {
        override val route: String = "learn"
        override val labelRes: Int = R.string.tab_learn
        override val testTag: String = "tab_learn"
    }

    data object AiCamera : AppDestination {
        override val route: String = "ai_camera"
        override val labelRes: Int = R.string.tab_ai_camera
        override val testTag: String = "tab_ai_camera"
    }

    data object Practice : AppDestination {
        override val route: String = "practice"
        override val labelRes: Int = R.string.tab_practice
        override val testTag: String = "tab_practice"
    }

    data object Profile : AppDestination {
        override val route: String = "profile"
        override val labelRes: Int = R.string.tab_profile
        override val testTag: String = "tab_profile"
    }
}

/** 底部导航从左到右的顺序；中间项是 AI 相机。 */
val GouyingBottomBarOrder: List<AppDestination> = listOf(
    AppDestination.Home,
    AppDestination.Learn,
    AppDestination.AiCamera,
    AppDestination.Practice,
    AppDestination.Profile,
)

/** 起始页（也是底部导航默认选中项与返回键的落点）。 */
val GouyingStartDestination: AppDestination = AppDestination.Home

/**
 * 底部导航切换：保留各 Tab 状态、避免重复入栈，并让返回键从任意 Tab 回到起始页（tasks 1.4）。
 */
fun NavHostController.navigateToGouyingTab(destination: AppDestination) {
    navigate(destination.route) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** 应用路由表：路由 → 页面（tasks 1.4）。 */
@Composable
fun GouyingNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = GouyingStartDestination.route,
        modifier = modifier,
    ) {
        addGouyingDestinations()
    }
}

private fun NavGraphBuilder.addGouyingDestinations() {
    composable(AppDestination.Home.route) { HomeScreen() }
    composable(AppDestination.Learn.route) { LearnScreen() }
    composable(AppDestination.AiCamera.route) { AiCameraScreen() }
    composable(AppDestination.Practice.route) { PracticeScreen() }
    composable(AppDestination.Profile.route) { ProfileScreen() }
}
