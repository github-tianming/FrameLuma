package com.gouying.app

import android.graphics.drawable.AdaptiveIconDrawable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gouying.app.ui.MainActivity
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 启动页 / 图标资源与「关于构影」页面验证（tasks 2.1 / 2.4）。
 */
@RunWith(AndroidJUnit4::class)
class AboutAndResourcesTest {

    @get:Rule(order = 0)
    val seedDeviceSetupComplete: SeedCompletedDeviceSetupRule = SeedCompletedDeviceSetupRule()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun profileOpensAboutPageWithLogoAndSlogan() {
        composeRule.onNodeWithTag("tab_profile").performClick()
        composeRule.onNodeWithTag("profile_about_entry").performClick()

        composeRule.onNodeWithTag("screen_about").assertIsDisplayed()
        composeRule.onNodeWithTag("about_logo").assertIsDisplayed()
        composeRule.onNodeWithTag("about_slogan").assertIsDisplayed()
        composeRule.onNodeWithText("构图有章，光影有法").assertIsDisplayed()
        // 页脚文案在长内容下方，可能在首屏之外，只断言节点存在
        composeRule.onNodeWithText("构影 GOUYING").assertExists()

        composeRule.onNodeWithTag("about_back").performClick()
        composeRule.onNodeWithTag("screen_profile").assertIsDisplayed()
    }

    @Test
    fun launcherAndSplashResourcesResolve() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val packageManager = context.packageManager

        val appInfo = packageManager.getApplicationInfo(context.packageName, 0)
        assertTrue("AndroidManifest 应声明 android:icon", appInfo.icon != 0)

        // API 26+ 解析为自适应图标（前景 + 背景 + 单色）
        val launcher = context.getDrawable(R.mipmap.ic_launcher)
        assertNotNull("mipmap/ic_launcher 应可解析", launcher)
        assertTrue("桌面图标应为自适应图标", launcher is AdaptiveIconDrawable)

        assertNotNull(context.getDrawable(R.drawable.ic_launcher_foreground))
        assertNotNull(context.getDrawable(R.drawable.ic_launcher_background))
        assertNotNull(context.getDrawable(R.drawable.ic_launcher_monochrome))
        assertNotNull("启动页矢量图形应可解析", context.getDrawable(R.drawable.splash_icon))
        assertNotNull("关于页品牌标志应可解析", context.getDrawable(R.drawable.gouying_logo))

        // 主标志 SVG 源文件随包携带
        val assetBytes = context.assets.open("brand/gouying-logo.svg").use { it.readBytes() }
        assertTrue("assets/brand/gouying-logo.svg 不应为空", assetBytes.isNotEmpty())
    }

    @Test
    fun legacyMipmapPngsAreBundled() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // anydpi-v26 的自适应图标在 API 26+ 优先于 PNG，运行时无法按密度加载 PNG；
        // 直接检查 APK 条目，确认 mdpi–xxxhdpi 五档 PNG 都已打包。
        val apkFile = java.io.File(context.applicationInfo.sourceDir)
        java.util.zip.ZipFile(apkFile).use { zip ->
            val names = zip.entries().asSequence().map { it.name }.toList()
            listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi").forEach { density ->
                val found = names.any { it.contains("mipmap-$density") && it.endsWith("ic_launcher.png") }
                assertTrue(
                    "APK 应包含 mipmap-$density 的 ic_launcher.png；ic_launcher 相关条目：${names.filter { it.contains("ic_launcher") }}",
                    found,
                )
            }
        }
    }
}
