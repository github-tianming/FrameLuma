# 四屏实现对照检查表（design/mockups）

- 对照基准：`gouying-screens.png`（源 `gouying-screens.html`，四屏 390×844 基准，深色优先）。
- 对照范围：`tasks.md` 第 2 组（品牌设计系统落地）完成时的实现状态。
- 当前阶段说明：四个业务页面本身尚未实现，分别由后续任务负责——首页 `tasks 6.2`、三分屏实验台 `tasks 7.6`、AI 相机 `tasks 13.6`、练习点评 `tasks 16.6`。本表逐屏核对**品牌层（色 / 字 / 间距 / 圆角 / 组件 / 导航）是否已就位**，并把**页面结构逐项标为待落地**，页面实现完成后按本表回归勾选。

图例：`[x]` 已对齐并验证；`[ ]` 未实现 / 待后续任务；`[~]` 组件已具备、页面未装配。

## 通用品牌层（四屏共用）

| 检查项 | 稿件 / 规范 | 实现位置 | 状态 |
| --- | --- | --- | --- |
| 主背景 / 卡片 / 抬升层面板 | ink `#0E1014` / surface `#171A21` / surfaceRaised `#20242E` | `brand/GouyingColors.kt`、`brand/GouyingTheme.kt` | [x] `GouyingTokensTest` 断言色值 |
| 语义色不混用 | 琥珀 light `#FFB454→#F28C28` = 学习 / 重点 / 主光示意；青 guide `#58C4C0` = 指导 / 构图箭头 / 提示胶囊 / 准备度环 / 可交互；绿 ok = 对齐 / 通过；红 warn = 过曝 / 错误 | `GouyingColors` + `HintChip` / `GuideArrow` / `ReadyRing` / `LightMarker` / `CritiqueCard` / `SelfCheckCard` | [x] |
| 文字与对比度 | 正文对比度 ≥ 4.5:1 | `GouyingTokensTest` 断言 20 组文字 / 背景组合均 ≥ 4.5:1 | [x] |
| 字号阶梯 | 展示 32–40 / 标题 22–26 / 正文 15–16 / 辅助 12–13，sp 跟随系统字体缩放 | `brand/GouyingTypography.kt` | [x] 全部 15 个样式落在阶梯内 |
| 间距 / 圆角 | 间距 4 / 8 / 12 / 16 / 24 / 32；圆角 卡片 20 / 胶囊 999 / 按钮 16 / 取景提示 14 | `brand/GouyingDimens.kt` | [x] |
| 动效时长 | ≤ 200ms，不循环闪烁 | `GouyingMotion`（120 / 160 / 200ms，上限 200） | [x] |
| 触控目标 | ≥ 44dp | `GouyingSizes.MinTouchTarget = 48dp`；可交互行 / 按钮按此高度实现 | [x] |
| 字体 | 系统中文无衬线（ColorOS 上即 MiSans），英文 GOUYING 宽字距 | `GouyingTypography` 未写死字体文件；字标见 `assets/brand/gouying-logo.svg` 与关于页 | [x] |
| 底部导航 | 五入口（首页 / 课程 / 中央琥珀圆形 AI 相机 / 练习 / 我的） | `ui/GouyingApp.kt`、`ui/NavGraph.kt` | [x] 中央按钮为琥珀渐变圆形 + 墨色镜头圆环（与稿件 `.cam` 一致）；真机导航测试通过 |
| 应用图标 / 主题图标 | 深色圆角底 + 取景框 + 三分网格 + 右上三分点琥珀光点；单色主题图标 | `res/drawable/ic_launcher_{foreground,background,monochrome}.xml`、`res/mipmap-anydpi-v26/ic_launcher.xml`、`res/mipmap-*/ic_launcher.png` | [x] 图标不含文字、不含联名元素；安全区按 66dp 圆计算 |
| 启动页 | 墨黑底 + 品牌图形，冷启动无白屏 | `res/values/themes.xml`、`res/values-v31/themes.xml`、`res/drawable/splash_icon.xml` | [x] 窗口背景与启动背景统一 `#0E1014` |
| 关于页 | 主标志 + 口号「构图有章，光影有法」 | `ui/screens/AboutScreen.kt`（由「我的」页进入）、`assets/brand/gouying-logo.svg`、`res/drawable-nodpi/gouying_logo.png` | [x] 真机仪器测试验证 |
| 组件库 | `HintChip` / `GuideArrow` / `ReadyRing` / `LightMarker` / `ParamSlider` / `SplitPaneTriple` / `CritiqueCard` / `SelfCheckCard` / `StepFlow`，以及规范列出的 `ExperimentCard` / `FolderCard` / `ModeBadge` | `brand/components/` | [x] 已实现 + `@Preview` 覆盖默认 / 长文案 / 空 / 加载态 + 仪器测试验证结构与交互（非像素截图比对） |

## 01 首页 · 学习路径与今日任务（稿件 294–360 行）

| 结构 | 稿件内容 | 当前实现 | 状态 |
| --- | --- | --- | --- |
| 顶部品牌区 | "构影 · 学习首页" + "今天，练哪一张？" + 等级标签 "Lv.2 入门" | 骨架占位页 `HomeScreen` 仅显示标题「今天，练哪一张？」与占位说明 | [ ] 待 `tasks 6.2` |
| 继续学习卡 | 所属模块标签、课时标题「白平衡：一张照片的情绪温度」、进度条、"继续"按钮 | 未实现 | [ ] 待 `tasks 6.2`（进度来自 `tasks 4 / 6.1`） |
| 7 天入门路径 | 横向可滑 D1–D7，已完成 ✓ / 当前高亮 / 未开始 | 未实现 | [ ] 待 `tasks 6.2` / 路径内容 `tasks 5.8` |
| 今日任务 | 3 条任务、勾选状态、行内操作按钮（已完成 / 去实验 / 去拍摄） | 未实现 | [ ] 待 `tasks 6.2` |
| 本地数据脚注 | "你的进度、练习与点评只保存在这台手机上；飞行模式也能学、能拍、能按离线基础分点评。" | 未实现 | [ ] 待 `tasks 6.2` / 数据去向说明 `tasks 4.4` |
| 底部五入口（首页选中） | 首页高亮 | 已实现 | [x] |
| 偏差备注 | 稿件中的「白平衡」课时与进度 2/4 为示意数据；实现时由课程内容包与本地进度驱动，不写死示意值。 | — | 记录 |

## 02 三分屏实验台 · 控制变量（稿件 375–421 行）

| 结构 | 稿件内容 | 当前实现 | 状态 |
| --- | --- | --- | --- |
| 顶栏 | 返回 + 标题「白平衡 · 三分屏实验」+ "只改 WB" 胶囊 | 未实现；`ModeBadge(highlighted = true)` 可承载胶囊 | [~] 待 `tasks 7.6` |
| 锁定参数条 | 快门 1/125 · 锁定 / ISO 100 · 锁定 / 对焦 AF · 锁定 / EV 0 · 锁定 | `ParamSlider(lockSummary, lockedParams)` 内置锁定参数条（`LockedParam`） | [~] 组件已实现，页面待 `tasks 7.6` |
| 三分屏主体 | 三列等比例；每格「模拟 / 实时」徽标 + 基准格「基准」角标 + 底部参数标签；支持切三行 | `SplitPaneTriple(specs, layout = Columns/Rows)`、`SplitPaneBadge`、`SplitPaneLayout` | [~] 组件已实现并测试，页面待 `tasks 7.6` |
| 模拟脚注 | "模拟为近似效果，最终以实时实拍为准" | `SplitPaneTriple` 默认脚注 `SPLIT_PANE_SIMULATED_FOOTNOTE` | [~] 组件已内置，页面待 `tasks 7.6` |
| 变量滑条 | "变量滑条 · 色温"、当前值 8000K、三档刻度 冷 3200K / 标准 5500K / 暖 8000K | `ParamSlider`（档位刻度 + 当前值 + 滑条） | [~] 组件已实现，页面待 `tasks 7.6` |
| 实时对比开关 + 保存实验卡 | "实时对比（实拍三连拍）" + "保存实验卡" | 未实现 | [ ] 页面待 `tasks 7.6`；实拍引擎 `tasks 7.4`；实验卡导出 `tasks 7.7` |
| 观察一下卡 | "观察一下" + 引导问题 + 口诀 | `StepFlow` 可承载「先操作 → 再原理 → 一句口诀」；实验台观察卡未实现 | [~] 待 `tasks 7.6` |
| 偏差备注 | 稿件 5500K / 3200K / 8000K 与当前 8000K 为示意档位；实现由 `VariablePlanGenerator`（`tasks 7.2`）按设备探测区间生成相对档位，不写死 OEM 数值。 | — | 记录 |

## 03 AI 相机 · 实时指导层（稿件 425–502 行）

| 结构 | 稿件内容 | 当前实现 | 状态 |
| --- | --- | --- | --- |
| 全屏取景 + 三分网格 | 取景画面、细线三分网格 | 未实现（骨架占位页 `AiCameraScreen`） | [ ] 待 `tasks 13.6`（相机源 `tasks 13`） |
| 主体角标 + 目标框 + 构图箭头 | 青色四角主体框、右上三分点虚线目标框、青色构图箭头 | `GuideArrow`（虚线目标框 + 箭头 + 深色描边；`aligned` 变绿并显示对勾） | [~] 组件已实现，页面待 `tasks 13.6` |
| 主光方向示意 | 左侧太阳图标 + 琥珀色虚线 + 标签「主光来自左侧」 | `LightMarker(label = "主光来自左侧")` | [~] 组件已实现，页面待 `tasks 13.6` |
| 顶部状态条 | "AI 指导中 · 只在本机"、4:3、更多 | 未实现 | [ ] 待 `tasks 13.6` |
| 隐藏指导 | "隐藏指导"按钮（一键清空取景层，≤200ms 淡出） | 未实现 | [ ] 待 `tasks 13.6`（动效上限已由 `GouyingMotion` 约束） |
| 目标标注 | "目标 · 右上三分点" | 未实现 | [ ] 待 `tasks 13.6` |
| 底部提示胶囊 + 次操作 | 「往右移，让主体落右上三分点」+ 次按钮「切 2x」+ 说明行 | `HintChip(text, actionLabel = "切 2x", onAction)`（单行 ≤14 字、深色半透明底、触控 ≥48dp） | [~] 组件已实现，页面待 `tasks 13.6` |
| 镜头条 | 0.6x / 1x / 2x 切换 | 未实现；`ModeBadge` 可承载选中态 | [ ] 待 `tasks 13.6` |
| 快门 + 准备度环 | 快门按钮 + 环 + 「可以拍」+「准备度 86 · 光线 82」 | `ReadyRing(score, caption)`（≥80 显示「可以拍」，环过渡 160ms） | [~] 组件已实现，页面待 `tasks 13.6` |
| 快门两侧入口 | 模式入口（人像模式）与相册入口 | 未实现 | [ ] 待 `tasks 13.6` |
| 偏差备注 | 稿件中「准备度 86」为示意值；实现阈值固定 80，达到只提示不阻止按快门。稿件顶部状态栏（9:41 / 5G / 电池）为示意，应用使用系统 edge-to-edge 状态栏。 | — | 记录 |

## 04 练习点评 · AI 老法师（稿件 504–585 行）

| 结构 | 稿件内容 | 当前实现 | 状态 |
| --- | --- | --- | --- |
| 顶部标题区 | "练习 · 同一事物，反复拍" + 文件夹名「楼下的咖啡杯」+ "＋ 新建练习" | 未实现（骨架占位页 `PracticeScreen`） | [ ] 待 `tasks 11.1 / 11.5` |
| 文件夹元信息 | 6 张 · 平均 79 分 · 白平衡 × 4 · 最近 2 小时前 | `FolderCard(title, meta, tags, onClick)` 可承载列表卡 | [~] 组件已实现，页面待 `tasks 11.5` |
| 参数筛选 chips | 全部 / 基准 / 白平衡 / 光线 / 构图 | 未实现；`ModeBadge` 可复用 | [ ] 待 `tasks 11.5` |
| 照片网格 | 3 列缩略图 + 分数角标 + 参数标签 + 选中描边 | 未实现 | [ ] 待 `tasks 11.5` |
| 点评卡头部 | "AI 老法师点评" + 模型来源（如「通义千问 · qwen-vl」） | `CritiqueCard(content.sourceLabel)` | [~] 组件已实现，页面待 `tasks 16.6` |
| 总分与等级 | 82 / 100 + 等级「优秀」+ 来源说明行 | `CritiqueCard`（`critiqueGrade`：≥80 优秀；来源由调用方如实传入） | [~] 组件已实现，页面待 `tasks 16.6` |
| 六维条 | 构图 88 / 光线 80 / 色彩与影调 85 / 对焦与清晰 84 / 主题与叙事 76 / 后期 74 | `CritiqueCard` 固定六维顺序；缺失或离线无法判断的维度显示「需云端 AI 或人工判断」 | [~] 组件已实现，页面待 `tasks 16.6` |
| 优点两条 | ✓ 侧逆光勾出杯沿高光… / ✓ 主体落在右下三分点… | `CritiqueCard`（strengths） | [~] 组件已实现，页面待 `tasks 16.6` |
| 问题 → 怎么改 | 两条「问题 / 怎么改」 | `CritiqueCard`（fixes：`CritiqueFix(problem, howToFix)`） | [~] 组件已实现，页面待 `tasks 16.6` |
| 下一步入口 | "打开三分屏 · 辅助线课 →" | `CritiqueCard(nextStep, onNextStep)` 可点击，触控 ≥48dp | [~] 组件已实现，页面待 `tasks 16.6` |
| 底部五入口（练习选中） | 练习高亮 | 已实现 | [x] |
| 偏差备注 | 稿件模型名与 82 / 71 分为示例；实现按用户 BYOK 配置如实标注来源（离线基础分 / 云端点评 / 人工），不展示未配置的模型名。 | — | 记录 |

## 复核结论与待办

- **品牌层已对齐**：色板与语义、字号阶梯、间距、圆角、动效上限、触控尺寸、正文对比度、底部五入口、应用图标、启动页、关于页、全部关键组件均已实现并通过 JVM 单测 / lint / 依赖审查 / 真机仪器测试。
- **页面结构未对齐（如实记录）**：四屏的页面内容均尚未实现，分别待 `tasks 6.2`（首页）、`tasks 7.6`（三分屏实验台）、`tasks 13.6`（AI 相机）、`tasks 16.6`（练习点评）。上述表格已把每一块结构映射到负责落地的任务号；这些任务完成后需回到本文件逐项改为 `[x]` 并截图复核。
- **组件验收口径**：项目未引入像素级截图比对框架（Paparazzi / Roborazzi），"组件快照测试"以**结构与交互语义断言**（androidTest `BrandComponentsTest` 11 项，2026-12-25 在一加 11 PHB110 / Android 16 上通过；连同导航与关于页共 16/16 通过）+ **@Preview 覆盖默认 / 长文案 / 空 / 加载态**记录，不宣称做过像素差异比对。
- **已知规范差异**：
  1. `design/README.md` 中 `line` 写为 `#262B36`，而 `brand-design-system/spec.md` 与令牌表为 `#2A2F3A`。实现与单测采用 spec 值 `#2A2F3A`；建议后续把 `design/README.md` 同步为 `#2A2F3A`。
  2. `spec.md` 写「深色优先，支持浅色主题」，`tasks 2.2` 写「跟随系统仅限深色」。实现按任务口径固定深色（`GouyingTheme` 不随系统浅色切换），浅色主题留待后续迭代。
  3. 稿件中所有示意数据（白平衡 5500K/3200K/8000K、准备度 86、总分 82、模型名「通义千问 · qwen-vl」）只用于视觉参考，实现时均来自真实探测 / 进度 / 点评结果，不写死为固定值。
