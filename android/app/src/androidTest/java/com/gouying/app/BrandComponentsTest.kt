package com.gouying.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gouying.app.brand.GouyingTheme
import com.gouying.app.brand.components.CritiqueCard
import com.gouying.app.brand.components.CritiqueContent
import com.gouying.app.brand.components.CritiqueDimension
import com.gouying.app.brand.components.CritiqueFix
import com.gouying.app.brand.components.ExperimentCard
import com.gouying.app.brand.components.FolderCard
import com.gouying.app.brand.components.GuideArrow
import com.gouying.app.brand.components.HintChip
import com.gouying.app.brand.components.LightMarker
import com.gouying.app.brand.components.ModeBadge
import com.gouying.app.brand.components.ParamSlider
import com.gouying.app.brand.components.ReadyRing
import com.gouying.app.brand.components.SelfCheckCard
import com.gouying.app.brand.components.SelfCheckOption
import com.gouying.app.brand.components.SplitPaneBadge
import com.gouying.app.brand.components.SplitPaneLayout
import com.gouying.app.brand.components.SplitPaneSpec
import com.gouying.app.brand.components.SplitPaneTriple
import com.gouying.app.brand.components.StepFlow
import com.gouying.app.brand.components.StepFlowContent
import com.gouying.app.brand.components.LockedParam
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 品牌通用组件仪器测试（tasks 2.3）。
 *
 * 说明：项目未引入像素截图比对框架（Paparazzi / Roborazzi），这里验证的是**结构与交互**语义
 * （文本、徽标、脚注、加载态、可点性、选中态、无障碍标签）以及真机上的实际渲染不崩溃；
 * 各组件同时提供 `@Preview` 覆盖默认 / 长文案 / 空 / 加载态，供 Android Studio 预览检查。
 */
@RunWith(AndroidJUnit4::class)
class BrandComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun hintChip_clampsLongTextAndHandlesActionClick() {
        var clicks = 0
        composeRule.setContent {
            GouyingTheme {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    HintChip(
                        text = "后退半步，让主体落在右上三分点",
                        actionLabel = "切 2x",
                        onAction = { clicks += 1 },
                    )
                }
            }
        }

        composeRule.onNodeWithText("后退半步，让主体落在右上三…").assertIsDisplayed()
        composeRule.onNodeWithText("切 2x").assertIsDisplayed()
        composeRule.onNodeWithTag("hint_chip_action").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun readyRing_showsReadyLabelAtThresholdAndClamps() {
        composeRule.setContent {
            GouyingTheme {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    ReadyRing(score = 86, caption = "准备度 86 · 光线 82")
                    ReadyRing(score = 79)
                    ReadyRing(score = 120)
                }
            }
        }

        composeRule.onNodeWithText("准备度 86 · 光线 82").assertIsDisplayed()
        // 86 与 120（收敛为 100）都应显示「可以拍」
        composeRule.onAllNodesWithText("可以拍", useUnmergedTree = true).assertCountEquals(2)
        composeRule.onNodeWithText("100").assertIsDisplayed()
        composeRule.onNodeWithText("再调整一下", useUnmergedTree = true).assertExists()
    }

    @Test
    fun guideArrow_andLightMarkerExposeSemantics() {
        composeRule.setContent {
            GouyingTheme {
                Column(modifier = Modifier.fillMaxSize()) {
                    GuideArrow(modifier = Modifier.height(240.dp), aligned = true)
                    LightMarker(modifier = Modifier.height(240.dp), label = "主光来自左侧")
                }
            }
        }

        composeRule.onNodeWithTag("guide_arrow")
            .assertContentDescriptionEquals("构图指导箭头")
        composeRule.onNodeWithText("主光来自左侧").assertIsDisplayed()
    }

    @Test
    fun paramSlider_showsTicksCurrentValueAndLockedParams() {
        composeRule.setContent {
            GouyingTheme {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    ParamSlider(
                        label = "变量滑条 · 色温",
                        currentValue = "8000K",
                        steps = listOf("冷 3200K", "标准 5500K", "暖 8000K"),
                        value = 1f,
                        onValueChange = {},
                        lockSummary = "只改 WB",
                        lockedParams = listOf(
                            LockedParam("快门", "1/125"),
                            LockedParam("ISO", "100"),
                            LockedParam("对焦", "AF"),
                        ),
                    )
                }
            }
        }

        composeRule.onNodeWithText("8000K").assertIsDisplayed()
        composeRule.onNodeWithText("冷 3200K").assertIsDisplayed()
        composeRule.onNodeWithText("暖 8000K").assertIsDisplayed()
        composeRule.onNodeWithText("只改 WB").assertIsDisplayed()
        composeRule.onNodeWithText("快门 1/125 · 锁定").assertIsDisplayed()
        composeRule.onNodeWithText("ISO 100 · 锁定").assertIsDisplayed()
        composeRule.onNodeWithTag("param_slider_control").assertExists()
    }

    @Test
    fun splitPaneTriple_showsThreePanesBadgesBaselineAndFootnote() {
        composeRule.setContent {
            GouyingTheme {
                SplitPaneTriple(
                    specs = listOf(
                        SplitPaneSpec("5500K · 标准", SplitPaneBadge.Simulated, isBaseline = true) { Text("A") },
                        SplitPaneSpec("3200K · 偏冷", SplitPaneBadge.Simulated) { Text("B") },
                        SplitPaneSpec("8000K · 偏暖", SplitPaneBadge.Live) { Text("C") },
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .height(360.dp),
                )
            }
        }

        composeRule.onNodeWithText("5500K · 标准").assertIsDisplayed()
        composeRule.onNodeWithText("3200K · 偏冷").assertIsDisplayed()
        composeRule.onNodeWithText("8000K · 偏暖").assertIsDisplayed()
        composeRule.onNodeWithTag("split_pane_baseline_0").assertExists()
        composeRule.onNodeWithText("基准").assertIsDisplayed()
        composeRule.onNodeWithTag("split_pane_badge_2").assertExists()
        composeRule.onAllNodesWithText("模拟", useUnmergedTree = true).assertCountEquals(2)
        composeRule.onNodeWithText("实时", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("模拟为近似效果，最终以实时实拍为准").assertIsDisplayed()
    }

    @Test
    fun splitPaneTriple_switchesToRowsLayout() {
        composeRule.setContent {
            GouyingTheme {
                SplitPaneTriple(
                    specs = listOf(
                        SplitPaneSpec("ISO 100", SplitPaneBadge.Live, isBaseline = true) { Text("A") },
                        SplitPaneSpec("ISO 800", SplitPaneBadge.Live) { Text("B") },
                        SplitPaneSpec("ISO 3200", SplitPaneBadge.Live) { Text("C") },
                    ),
                    layout = SplitPaneLayout.Rows,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .height(420.dp),
                )
            }
        }

        composeRule.onNodeWithTag("split_pane_rows").assertExists()
        composeRule.onNodeWithTag("split_pane_2").assertExists()
        composeRule.onNodeWithText("ISO 3200").assertIsDisplayed()
    }

    @Test
    fun critiqueCard_showsLoadingState() {
        composeRule.setContent {
            GouyingTheme {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    CritiqueCard(content = null, isLoading = true, loadingMessage = "正在请老法师看片…")
                }
            }
        }

        composeRule.onNodeWithTag("critique_loading").assertIsDisplayed()
        composeRule.onNodeWithText("正在请老法师看片…").assertIsDisplayed()
    }

    @Test
    fun critiqueCard_showsScoreDimensionsFixesAndNextStep() {
        var nextStepClicks = 0
        composeRule.setContent {
            GouyingTheme {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    CritiqueCard(
                        content = CritiqueContent(
                            totalScore = 82,
                            sourceLabel = "离线基础分 71 · 云端点评 82",
                            dimensions = listOf(
                                CritiqueDimension("构图", 88),
                                CritiqueDimension("光线", 80),
                                CritiqueDimension("色彩与影调", 85),
                            ),
                            strengths = listOf("侧逆光勾出了杯沿高光"),
                            fixes = listOf(CritiqueFix("背景招牌太抢戏", "右移半步换到纯色墙前")),
                            nextStep = "打开三分屏 · 辅助线课",
                        ),
                        onNextStep = { nextStepClicks += 1 },
                    )
                }
            }
        }

        composeRule.onNodeWithText("82").assertIsDisplayed()
        composeRule.onNodeWithText("优秀").assertIsDisplayed()
        composeRule.onNodeWithText("离线基础分 71 · 云端点评 82").assertIsDisplayed()
        composeRule.onNodeWithText("侧逆光勾出了杯沿高光").assertIsDisplayed()
        composeRule.onNodeWithText("背景招牌太抢戏").assertIsDisplayed()
        composeRule.onNodeWithText("右移半步换到纯色墙前").assertIsDisplayed()
        // 缺失的三个维度必须如实标注「需云端 AI 或人工判断」
        composeRule.onAllNodesWithText("需云端 AI 或人工判断", useUnmergedTree = true).assertCountEquals(3)
        composeRule.onNodeWithTag("critique_next_step").performClick()
        assertEquals(1, nextStepClicks)
    }

    @Test
    fun selfCheckCard_selectsOptionAndShowsSkipNote() {
        composeRule.setContent {
            GouyingTheme {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    var selected by remember { mutableStateOf<SelfCheckOption?>(null) }
                    SelfCheckCard(
                        question = "打开系统相机【更多 → 专业】，能看到四个滑块吗？",
                        selected = selected,
                        onSelect = { selected = it },
                    )
                }
            }
        }

        composeRule.onNodeWithText("找到了").assertIsDisplayed()
        composeRule.onNodeWithText("没找到").assertIsDisplayed()
        composeRule.onNodeWithText("和我的不一样").assertIsDisplayed()

        composeRule.onNodeWithTag("self_check_option_different").performClick()
        composeRule.onNodeWithTag("self_check_option_different").assertIsSelected()
        composeRule.onNodeWithTag("self_check_note").assertIsDisplayed()
        composeRule.onNodeWithText("记为本机界面差异，不影响本课完成，可跳过").assertIsDisplayed()
    }

    @Test
    fun stepFlow_rendersActionPrincipleAndMnemonic() {
        composeRule.setContent {
            GouyingTheme {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    StepFlow(
                        content = StepFlowContent(
                            actions = listOf("打开三分屏实验", "把三格拖到偏冷 / 标准 / 偏暖"),
                            principle = "白平衡告诉手机现在的光是什么颜色。",
                            mnemonic = "白平衡，就是告诉手机「现在的光是什么颜色」。",
                        ),
                    )
                }
            }
        }

        composeRule.onNodeWithText("先操作").assertIsDisplayed()
        composeRule.onNodeWithText("再原理").assertIsDisplayed()
        composeRule.onNodeWithText("一句口诀").assertIsDisplayed()
        composeRule.onNodeWithText("打开三分屏实验").assertIsDisplayed()
        composeRule.onNodeWithText("白平衡告诉手机现在的光是什么颜色。").assertIsDisplayed()
        composeRule.onNodeWithText("白平衡，就是告诉手机「现在的光是什么颜色」。").assertIsDisplayed()
    }

    @Test
    fun extraCards_renderAndClick() {
        var folderClicks = 0
        composeRule.setContent {
            GouyingTheme {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    ModeBadge(text = "专业模式", highlighted = true)
                    FolderCard(
                        title = "楼下的咖啡杯",
                        meta = "6 张 · 平均 79 分",
                        tags = listOf("白平衡 × 4"),
                        onClick = { folderClicks += 1 },
                    )
                    ExperimentCard(
                        title = "白平衡 · 三分屏实验",
                        parameterLabels = listOf("5500K", "3200K", "8000K"),
                        badge = SplitPaneBadge.Simulated,
                        sourceNote = "模拟为近似效果，最终以实时实拍为准",
                    )
                }
            }
        }

        composeRule.onNodeWithText("专业模式").assertIsDisplayed()
        composeRule.onNodeWithText("楼下的咖啡杯").assertIsDisplayed()
        composeRule.onNodeWithTag("folder_card").performClick()
        assertEquals(1, folderClicks)
        composeRule.onNodeWithTag("experiment_card").assertExists()
        composeRule.onNodeWithText("8000K").assertIsDisplayed()
        assertTrue(true)
    }
}
