package com.gouying.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gouying.app.GouyingApplication
import com.gouying.app.R
import com.gouying.app.brand.GouyingColors
import com.gouying.app.device.CameraCapabilityProbe
import com.gouying.app.device.DeviceCapabilityResolver
import com.gouying.app.device.DeviceIdentity
import com.gouying.app.device.DeviceProfileCatalog
import com.gouying.app.device.DeviceSetupRecord
import com.gouying.app.device.DeviceSetupStore
import com.gouying.app.device.LessonAvailabilityResolver
import com.gouying.app.ui.screens.DeviceSetupScreen
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** 首启闸门状态：加载中 → 未完成识别（展示引导页）/ 已完成（展示主界面）。 */
private sealed interface SetupGateState {
    data object Loading : SetupGateState
    data object Required : SetupGateState
    data class Completed(val record: DeviceSetupRecord) : SetupGateState
}

/**
 * 应用生产入口：从 [GouyingApplication] 的 AppContainer 取设备服务与当前 Build 身份。
 * 首启引导与主界面见 [GouyingAppRoot]。
 */
@Composable
fun GouyingApp() {
    val context = LocalContext.current
    val container = remember(context) { (context.applicationContext as GouyingApplication).container }
    GouyingAppRoot(
        deviceSetupStore = container.deviceSetupStore,
        catalog = container.deviceProfileCatalog,
        capabilityProbe = container.cameraCapabilityProbe,
        identity = remember { DeviceIdentity.current() },
        capabilityResolver = container.deviceCapabilityResolver,
        lessonResolver = container.lessonAvailabilityResolver,
    )
}

/**
 * 应用根（tasks 1.4 / 3.6）：先看首启设备识别结果——
 * 尚未完成（DataStore 无记录）→ 展示 [DeviceSetupScreen]（一加 11 提示已编排课程 / 其它机型三问向导）；
 * 已完成 → 展示 Scaffold + 五入口底部导航。
 *
 * 依赖全部由参数注入：仪器测试可用假身份与隔离的 DataStore 覆盖一加 11 与通用两条首启路径。
 */
@Composable
fun GouyingAppRoot(
    deviceSetupStore: DeviceSetupStore,
    catalog: DeviceProfileCatalog,
    capabilityProbe: CameraCapabilityProbe,
    identity: DeviceIdentity,
    modifier: Modifier = Modifier,
    capabilityResolver: DeviceCapabilityResolver = remember { DeviceCapabilityResolver() },
    lessonResolver: LessonAvailabilityResolver = remember { LessonAvailabilityResolver() },
) {
    val setupScope = rememberCoroutineScope()
    val setupState by remember(deviceSetupStore) {
        deviceSetupStore.record.map<DeviceSetupRecord?, SetupGateState> { record ->
            if (record == null) SetupGateState.Required else SetupGateState.Completed(record)
        }
    }.collectAsState(initial = SetupGateState.Loading)

    when (val state = setupState) {
        SetupGateState.Loading -> Box(
            modifier = modifier
                .fillMaxSize()
                .background(GouyingColors.Ink)
                .testTag("device_setup_loading"),
        )
        SetupGateState.Required -> DeviceSetupScreen(
            identity = identity,
            catalog = catalog,
            onComplete = { record -> setupScope.launch { deviceSetupStore.save(record) } },
            modifier = modifier.fillMaxSize(),
        )
        is SetupGateState.Completed -> GouyingMainScaffold(
            deviceSetupStore = deviceSetupStore,
            catalog = catalog,
            capabilityProbe = capabilityProbe,
            identity = identity,
            currentRecord = state.record,
            capabilityResolver = capabilityResolver,
            lessonResolver = lessonResolver,
            modifier = modifier.fillMaxSize(),
        )
    }
}

/**
 * 应用主外壳：Scaffold + 五入口底部导航（tasks 1.4）。
 * 中央 AI 相机入口为圆形高亮按钮（design.md 决策 10 的视觉语言）。
 */
@Composable
private fun GouyingMainScaffold(
    deviceSetupStore: DeviceSetupStore,
    catalog: DeviceProfileCatalog,
    capabilityProbe: CameraCapabilityProbe,
    identity: DeviceIdentity,
    currentRecord: DeviceSetupRecord,
    capabilityResolver: DeviceCapabilityResolver,
    lessonResolver: LessonAvailabilityResolver,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: GouyingStartDestination.route
    val saveScope = rememberCoroutineScope()
    val deviceDependencies = remember(
        identity,
        catalog,
        capabilityProbe,
        deviceSetupStore,
        currentRecord,
        capabilityResolver,
        lessonResolver,
        saveScope,
    ) {
        GouyingDeviceDependencies(
            identity = identity,
            catalog = catalog,
            capabilityProbe = capabilityProbe,
            setupStore = deviceSetupStore,
            currentRecord = currentRecord,
            saveSetupRecord = { record -> saveScope.launch { deviceSetupStore.save(record) } },
            capabilityResolver = capabilityResolver,
            lessonResolver = lessonResolver,
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = GouyingColors.Ink,
        bottomBar = {
            GouyingBottomBar(
                currentRoute = currentRoute,
                onSelect = { destination -> navController.navigateToGouyingTab(destination) },
            )
        },
    ) { innerPadding ->
        GouyingNavHost(
            navController = navController,
            deviceDependencies = deviceDependencies,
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
        containerColor = GouyingColors.Surface,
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
                                .background(Brush.linearGradient(GouyingColors.LightGradient))
                                .semantics { contentDescription = aiCameraLabel },
                            contentAlignment = Alignment.Center,
                        ) {
                            // 中央 AI 相机按钮：琥珀渐变圆形 + 墨色镜头圆环（与界面稿 .cam 一致）
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .border(2.5.dp, GouyingColors.Ink, CircleShape),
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
                        selectedIconColor = GouyingColors.Light,
                        selectedTextColor = GouyingColors.Light,
                        indicatorColor = GouyingColors.Surface,
                        unselectedIconColor = GouyingColors.Muted,
                        unselectedTextColor = GouyingColors.Muted,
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
