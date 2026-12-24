package com.gouying.app.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.gouying.app.R
import com.gouying.app.device.CameraCapabilityProbe
import com.gouying.app.device.DeviceCapabilityResolver
import com.gouying.app.device.DeviceIdentity
import com.gouying.app.device.DeviceProfileCatalog
import com.gouying.app.device.DeviceSetupRecord
import com.gouying.app.device.DeviceSetupStore
import com.gouying.app.device.LessonAvailabilityResolver
import com.gouying.app.device.toGenericAnswers
import com.gouying.app.ui.screens.AboutScreen
import com.gouying.app.ui.screens.AiCameraScreen
import com.gouying.app.ui.screens.DeviceProfileScreen
import com.gouying.app.ui.screens.DeviceSetupScreen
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

/** 关于页路由（tasks 2.4）：详情路由，不属于底部导航的五个一级入口。 */
const val ABOUT_ROUTE: String = "about"

/** 设备档案与能力页路由（tasks 3.3–3.5）。 */
const val DEVICE_PROFILE_ROUTE: String = "device_profile"

/** 重新运行设备自检路由（tasks 3.6，向导可重跑）。 */
const val DEVICE_SETUP_ROUTE: String = "device_setup"

/**
 * 设备能力相关依赖（由 [GouyingAppRoot] 注入；仪器测试可替换身份 / 档案 / 探测 / 存储）。
 */
data class GouyingDeviceDependencies(
    val identity: DeviceIdentity,
    val catalog: DeviceProfileCatalog,
    val capabilityProbe: CameraCapabilityProbe,
    val setupStore: DeviceSetupStore,
    val currentRecord: DeviceSetupRecord,
    val saveSetupRecord: (DeviceSetupRecord) -> Unit,
    val capabilityResolver: DeviceCapabilityResolver,
    val lessonResolver: LessonAvailabilityResolver,
)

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

/** 应用路由表：路由 → 页面（tasks 1.4；详情路由 2.4 / 3.6）。 */
@Composable
fun GouyingNavHost(
    navController: NavHostController,
    deviceDependencies: GouyingDeviceDependencies,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = GouyingStartDestination.route,
        modifier = modifier,
    ) {
        addGouyingDestinations(navController, deviceDependencies)
    }
}

private fun NavGraphBuilder.addGouyingDestinations(
    navController: NavHostController,
    deviceDependencies: GouyingDeviceDependencies,
) {
    composable(AppDestination.Home.route) { HomeScreen() }
    composable(AppDestination.Learn.route) { LearnScreen() }
    composable(AppDestination.AiCamera.route) { AiCameraScreen() }
    composable(AppDestination.Practice.route) { PracticeScreen() }
    composable(AppDestination.Profile.route) {
        ProfileScreen(
            onOpenAbout = { navController.navigate(ABOUT_ROUTE) },
            onOpenDeviceProfile = { navController.navigate(DEVICE_PROFILE_ROUTE) },
            onRerunDeviceSetup = { navController.navigate(DEVICE_SETUP_ROUTE) },
        )
    }
    composable(ABOUT_ROUTE) {
        AboutScreen(onBack = { navController.popBackStack() })
    }
    composable(DEVICE_PROFILE_ROUTE) {
        val answers = remember(deviceDependencies.currentRecord) {
            deviceDependencies.currentRecord.toGenericAnswers()
        }
        DeviceProfileScreen(
            identity = deviceDependencies.identity,
            catalog = deviceDependencies.catalog,
            answers = answers,
            probe = deviceDependencies.capabilityProbe,
            onBack = { navController.popBackStack() },
            resolver = deviceDependencies.capabilityResolver,
            lessonResolver = deviceDependencies.lessonResolver,
        )
    }
    composable(DEVICE_SETUP_ROUTE) {
        DeviceSetupScreen(
            identity = deviceDependencies.identity,
            catalog = deviceDependencies.catalog,
            existingRecord = deviceDependencies.currentRecord,
            onComplete = { record ->
                deviceDependencies.saveSetupRecord(record)
                navController.popBackStack()
            },
            onCancel = { navController.popBackStack() },
        )
    }
}
