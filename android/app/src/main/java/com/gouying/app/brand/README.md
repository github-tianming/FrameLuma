# brand —— 品牌设计系统

- 职责：设计令牌（颜色 / 字号 / 圆角 / 间距 / 动效）与品牌通用组件（`HintChip`、`GuideArrow`、`ReadyRing`、`LightMarker`、`ParamSlider`、`SplitPaneTriple`、`CritiqueCard`、`SelfCheckCard`、`StepFlow`，以及 `ExperimentCard`、`FolderCard`、`ModeBadge`）。
- 设计依据：`design.md` 决策 10；视觉资产在仓库 `design/` 目录；规格见 `specs/brand-design-system/spec.md`。
- 对应：`tasks.md` 第 2 组。

## 令牌（`com.gouying.app.brand`）

| 文件 | 内容 |
| --- | --- |
| `GouyingColors.kt` | ink `#0E1014`、surface `#171A21`、surfaceRaised `#20242E`、paper `#F5F0E6`、muted `#9AA1AF`、light `#FFB454` / lightDeep `#F28C28`、guide `#58C4C0`、warn `#FF6B5E`、ok `#6FCF97`、line `#2A2F3A`，以及取景层半透明底 `Scrim` / `ScrimStrong` 与主光渐变 |
| `GouyingTypography.kt` | 字号阶梯：展示 40/36/32、标题 26/24/22、正文 16/15、辅助 13/12（全部 sp，跟随系统字体缩放） |
| `GouyingDimens.kt` | 间距 4/8/12/16/24/32、圆角 卡片 20 / 胶囊 999 / 按钮 16 / 取景提示 14、动效 120/160/200ms（上限 200）、最小触控 48dp、Material Shapes |
| `GouyingTheme.kt` | `GouyingTheme`：深色优先、固定深色（tasks 2.2 口径「跟随系统仅限深色」），映射 `darkColorScheme` + 字体 + 形状 |
| `GouyingTokensPreview.kt` | `@Preview` 令牌一览（色板、字号、间距、圆角、动效、主按钮） |

## 组件（`com.gouying.app.brand.components`）

| 组件 | 说明 | 规范要点 |
| --- | --- | --- |
| `HintChip` | 取景层提示胶囊 + 可选一键操作 | 单行 ≤14 字（`clampHintText`）、深色半透明底、操作触控 ≥48dp |
| `GuideArrow` | 青色构图箭头 + 虚线目标框 | 2dp 线 + 深色描边；`aligned` 变绿并在框内画对勾 + 状态描述 |
| `ReadyRing` | 0–100 准备度环 | ≥80 显示「可以拍」、160ms 过渡、`clampReadiness` |
| `LightMarker` | 主光方向示意 | 琥珀色虚线 + 太阳图标 + 可选标签，带深色描边 |
| `ParamSlider` | 变量滑条 | 档位刻度 + 当前值 + 锁定参数条（`LockedParam` / `lockSummary`） |
| `SplitPaneTriple` | 三分屏容器（三列 / 三行） | 固定 3 格、`SplitPaneBadge`（模拟 / 实时）、基准角标、参数标签、模拟脚注 |
| `CritiqueCard` | 点评卡 | 总分 / 等级 / 来源、固定六维（缺失标「需云端 AI 或人工判断」）、优点、问题→怎么改、下一步、加载态 |
| `SelfCheckCard` | 自检卡 | 选项「找到了 / 没找到 / 和我的不一样」；后两项显示可跳过说明 |
| `StepFlow` | 步骤流 | 先操作 → 再原理 → 一句口诀 |
| `ModeBadge` / `FolderCard` / `ExperimentCard` | 模式标签 / 练习文件夹卡 / 实验卡 | spec 关键组件规范中的轻量实现，统一色与圆角 |

测试：JVM 纯逻辑与令牌断言见 `src/test/java/com/gouying/app/brand/`；真机结构与交互断言见 `src/androidTest/java/com/gouying/app/BrandComponentsTest.kt`（项目未引入像素级截图比对框架，@Preview 覆盖默认 / 长文案 / 空 / 加载态）。
