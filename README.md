# FrameLuma · 构影（GOUYING）

> 构图有章，光影有法。

教手机小白学摄影（**构图 + 光影**）的 Android 应用：把「专业知识 → 手把手课程 → 实时拍摄指导 → 同题反复练 → 专业点评」连成闭环，首发按**一加 11** 的影像能力编排课程。

- **无服务端**：无账号、无遥测、无广告；课程进度、练习照片、点评记录全部留在用户机子上；飞行模式可完成课程、三分屏实验、内置 AI 相机指导与端侧基础评分。
- **教学部分**：专业模式三分屏实验台（同源同帧，只改一个变量，如实标注「模拟 / 实时」）、一加 11 模式图鉴（适用场景 / 入口 / 避坑 / 场景决策助手）、光影工坊（光向、器材对比、布光示意图）、后期修图教室（以 ColorOS 相册编辑器为主线）、自由练习（主题文件夹 + 同题多拍）。
- **AI 相机部分**：内置 AI 相机实时指导（端侧感知、提示仲裁、可拍准备度 0–100、构图箭头与主光方向示意线）+ 覆盖一加系统相机的悬浮指导夹层（只读屏幕、不控制相机、不代按快门）。
- **大模型点评（BYOK）**：用户自带 Key 直连厂商多模态 API（OpenAI 兼容 / Anthropic / Gemini 及国内厂商预设），未配 Key 或失败时回退端侧基础评分并如实标注来源。

## 仓库结构

| 目录 | 内容 |
| --- | --- |
| `openspec/` | 规格驱动变更。`openspec/changes/add-gouying-app/` 下有 `proposal.md`、`design.md`（12 条技术决策）、`tasks.md`（18 组 121 条任务，第 1 组已完成）与 14 份 `specs/*/spec.md` |
| `android/` | Android 工程（Kotlin + Jetpack Compose Material 3，`com.gouying.app`，minSdk 29 / targetSdk 36 / compileSdk 36）。构建说明见 [`android/README.md`](android/README.md) |
| `design/` | 品牌资产：应用图标、主标志（含单色版）、主海报、四个关键界面高保真稿（HTML + PNG）、一加 11 真机截图；清单见 [`design/README.md`](design/README.md) |

## 当前进度

- **tasks 第 1 组（工程脚手架与架构地基）已完成**并在真机一加 11（PHB110，Android 16）验证：
  - `:app:check` 通过（JVM 单元测试 7 项、`lintDebug` 0 问题、`verifyBannedDependencies` 禁止 GMS / Firebase / 广告 / 埋点 / 崩溃上报 SDK）
  - `connectedDebugAndroidTest` 真机 2 项导航用例通过（五入口切换、返回键回首页）
- 骨架期说明：五个一级页面为占位页；`AppContainer` 的四个业务槽位（数据库 / DataStore / 感知引擎 / AI 适配器）暂为占位对象，按 `tasks.md` 第 4 / 12 / 15 组接入真实实现。
- 下一步：`tasks.md` 第 2 组（品牌设计系统落地：自适应图标、设计令牌、通用组件）。

## 构建

见 [`android/README.md`](android/README.md)（JDK 17、Gradle 8.11.1 Wrapper、Android SDK platform 36；含中文用户名环境下 `GRADLE_USER_HOME` / `TEMP` 需指向纯 ASCII 路径的注意事项）。

## 设计资产预览

| 图标 | 主标志 |
| --- | --- |
| ![应用图标](design/brand/gouying-app-icon-512.png) | ![主标志](design/brand/gouying-logo.png) |

海报与界面稿：`design/poster/gouying-poster.png`、`design/mockups/gouying-screens.png`；真机截图：`design/screenshots/`。
