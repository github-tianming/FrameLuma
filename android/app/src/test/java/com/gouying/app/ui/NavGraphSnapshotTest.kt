package com.gouying.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * 路由表结构快照测试（tasks 1.4）。
 *
 * 说明：这是对底部导航顺序 / 路由 / testTag 的**结构快照**（JVM 可跑），不是像素级视觉截图；
 * 页面显示与点击的验证见 androidTest 的 NavigationSmokeTest（需真机或模拟器）。
 */
class NavGraphSnapshotTest {

    @Test
    fun bottomBarOrderMatchesSnapshot() {
        val snapshot = GouyingBottomBarOrder.joinToString(separator = "\n") { destination ->
            "${destination.route}|${destination.testTag}|${destination::class.simpleName}"
        }
        val expected = requireNotNull(javaClass.classLoader?.getResourceAsStream("snapshots/nav_graph.txt")) {
            "缺少快照文件 snapshots/nav_graph.txt"
        }.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()

        assertEquals(expected, snapshot)
    }

    @Test
    fun bottomBarHasFiveEntriesWithCenterAiCameraAndUniqueRoutes() {
        assertEquals(5, GouyingBottomBarOrder.size)
        assertEquals(AppDestination.AiCamera, GouyingBottomBarOrder[2])
        assertEquals(GouyingBottomBarOrder.size, GouyingBottomBarOrder.map { it.route }.toSet().size)
        assertEquals(GouyingBottomBarOrder.size, GouyingBottomBarOrder.map { it.testTag }.toSet().size)
        GouyingBottomBarOrder.forEach { destination ->
            assertNotEquals("labelRes 不应为空", 0, destination.labelRes)
        }
    }

    @Test
    fun startDestinationIsHome() {
        assertEquals(AppDestination.Home, GouyingStartDestination)
        assertEquals("home", GouyingStartDestination.route)
    }
}
