# Tasks

> 实施顺序：第 1–2 组是地基（工程 + 品牌令牌）；第 3–5 组是数据与内容底座；第 6–13 组按"教学板块 → 练习与点评 → AI 相机"推进，其中第 12 组（端侧感知）须先于第 13–14 组完成；第 14 组（悬浮夹层）独立于教学板块，可并行；第 15–16 组（BYOK 与点评）依赖第 11 组与第 12 组的感知结果；第 17–18 组为验收与发布。
>
> 约定：每条任务括号内为**验证方法**。"真机"指一加 11（ColorOS 16 / Android 16，另抽 ColorOS 14 复验）；未标注的验证为 JVM 单元测试或仪器测试。所有 `spec.md` 的 WHEN/THEN 场景在对应任务完成后用测试或真机步骤逐条勾对。

## 1. 工程脚手架与架构地基

- [x] 1.1 创建 Android 工程 `android/`：包名 `com.gouying.app`，Kotlin 2.x、Jetpack Compose（Material 3）、`minSdk 29`、`targetSdk 36`、`compileSdk 36`，Gradle Version Catalog 锁定全部依赖版本（验证：`./gradlew :app:assembleDebug` 通过，APK 可安装启动显示空壳首页）
- [x] 1.2 按 `design.md` 决策 1 建分包骨架：`ui/ brand/ content/ device/ camera/ vision/ lab/ coach/ overlay/ critique/ ai/ data/ di/`，每包放至少一个占位接口与包级 README 注释（验证：编译通过，包结构与设计文档一致）
- [x] 1.3 接入手动依赖注入容器 `AppContainer`（在 `Application` 内初始化，提供数据库、DataStore、感知引擎、AI 适配器的单例），禁止引入服务定位器式的全局可变单例（验证：`AppContainer` 单元测试可构造出全部依赖）
- [x] 1.4 搭五入口底部导航（首页 / 课程 / AI 相机 / 练习 / 我的）与 Compose 路由表，中央 AI 相机入口为圆形高亮按钮（验证：五个页面可互相切换，返回栈行为正确；`ui/NavGraph.kt` 快照测试）
- [x] 1.5 配置 AndroidManifest 权限最小集：`CAMERA`、`INTERNET`、`ACCESS_NETWORK_STATE`、`SYSTEM_ALERT_WINDOW`（可选，悬浮夹层）、`FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_MEDIA_PROJECTION`、`POST_NOTIFICATIONS`；不声明定位、通讯录、短信、存储读写（验证：合并后的 Manifest 仅含上述权限；`aapt dump permissions` 核对）
- [x] 1.6 建立构建期 `lint` 与依赖审查：禁止引入 Google Play 服务（`com.google.android.gms:*`）、Firebase、任何广告 / 埋点 / 崩溃上报 SDK（验证：Gradle 依赖树中无上述坐标；CI 脚本 grep 依赖报告为 0）
- [x] 1.7 搭建 JVM 单元测试与 Android 仪器测试目录及 `MockWebServer`、Turbine（Flow 测试）测试依赖（验证：`./gradlew :app:testDebugUnitTest` 与 `connectedDebugAndroidTest` 各跑通一个样例测试）
  - 完成备注（2026-12-22，一加 11 PHB110 / Android 16 上验证）：1.3 的 `settingsStore` / `database` / `perceptionEngine` / `aiProvider` 四个槽位当前指向 `di/ScaffoldModules.kt` 占位对象，真实实现由 tasks 4.1 / 4.2 / 12.2 / 15.1 接入时替换；1.4 的 `NavGraphSnapshotTest` 是路由表结构快照（JVM），页面切换与返回栈由真机仪器测试 `NavigationSmokeTest` 覆盖；1.5 的 APK 实际权限 = 清单 7 项 + `androidx.core` 自动合并的应用自签名权限 `com.gouying.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`（非隐私权限）。

## 2. 品牌设计系统落地

- [x] 2.1 将 `design/brand/gouying-app-icon.svg` 转为自适应图标资源：`mipmap-anydpi-v26/ic_launcher.xml` + 前景矢量 drawable（安全区 66% 内）+ 背景色 `#0E1014`，输出 mdpi–xxxhdpi PNG，并加单色主题图标 `ic_launcher_monochrome`（推导自 `gouying-logo-monochrome.svg`）（验证：API 33+ 桌面显示主题图标；Android Studio Image Asset 无安全区裁切警告；真机桌面长按看图标圆角遮罩下图形完整）
- [x] 2.2 实现 `brand/` 设计令牌：`GouyingColors`（ink `#0E1014`、surface `#171A21`、paper `#F5F0E6`、muted `#9AA1AF`、light 渐变 `#FFB454→#F28C28`、guide `#58C4C0`、warn `#FF6B5E`、ok `#6FCF97`）、字号阶梯、圆角、间距、动效时长（≤200ms），并提供 `GouyingTheme`（深色优先，跟随系统仅限深色）（验证：令牌单测断言色值与 `design.md` 决策 10 一致；Compose Preview 渲染令牌一览）
- [x] 2.3 实现品牌通用组件：`HintChip`（提示胶囊，单行 ≤14 汉字）、`GuideArrow`（青色箭头 + 虚线目标框）、`ReadyRing`（0–100 环）、`LightMarker`（琥珀虚线 + 光源图标）、`ParamSlider`、`SplitPaneTriple`（三列 / 三行切换容器）、`CritiqueCard`、`SelfCheckCard`（自检卡：选项"找到了 / 没找到 / 和我的不一样"）、`StepFlow`（先操作→再原理→一句口诀）（验证：组件快照测试通过；`@Preview` 参数覆盖空 / 长文案 / 加载态）
- [x] 2.4 准备启动页与品牌资源：`values/themes.xml` 启动窗口背景 `#0E1014`、`drawable/splash_icon.xml`（矢量 logo 图形）、`res/raw` 或 `assets/brand/` 放主标志 SVG 供"关于"页展示（验证：冷启动无白屏闪烁；关于页显示 logo 与口号「构图有章，光影有法」）
- [x] 2.5 检查品牌合规：无任何一加（OnePlus）红色、哈苏（Hasselblad）红标 / H 标 / 名称商标元素，文案仅以"一加 11"作为机型兼容说明出现（验证：全局 grep `一加|哈苏|OnePlus|Hasselblad` 仅出现在设备档案与课程文字说明中，不出现在图标 / 启动图 / 主视觉）
- [x] 2.6 复核 `design/mockups/gouying-screens.png` 与实现稿的四个页面（首页 / 三分屏实验台 / AI 相机 / 练习点评）关键结构一一对应，偏差记录到 `design/mockups/README.md`（验证：逐屏对照检查表勾选）
  - 完成备注（2026-12-25，一加 11 PHB110 / Android 16 验证）：2.1 前景 / 背景 / 单色矢量（安全区按 66dp 圆缩放，前景最大半径 ≈30.3dp < 33dp）、`mipmap-anydpi-v26/ic_launcher.xml`、mdpi–xxxhdpi PNG（48/72/96/144/192，APK 打包校验通过）、Manifest `android:icon` 与 lint 清理已完成；`app/lint.xml` 说明了 288dp 启动图标（Android 12 规范）与 `mipmap-anydpi-v26` 路径的 lint 忽略原因；ColorOS 安装确认页实际展示了圆角遮罩下的图标（框 + 光点可辨）。2.2 `brand/GouyingColors|Typography|Dimens|Theme` 与 `GouyingTokensPreview` 已完成，固定深色，旧 `ui/theme` 与 `BrandTokens` 占位已删除。2.3 12 个组件（9 个必需 + 规范列出的 `ModeBadge` / `FolderCard` / `ExperimentCard`）+ `@Preview`（默认 / 长文案 / 空 / 加载态）+ 逻辑单测 + 真机 `BrandComponentsTest` 11 项通过；项目未引入 Paparazzi / Roborazzi，「组件快照测试」以结构 / 交互语义断言 + `@Preview` 记录，不是像素差异比对。2.4 `splash_icon.xml`、`values-v31/themes.xml`、`assets/brand/gouying-logo.svg`、`drawable-nodpi/gouying_logo.png`（透明底 1200×440）、关于页（`ui/screens/AboutScreen.kt`，路由 `about`，由「我的」进入）已完成；真机 `AboutAndResourcesTest` 验证关于页显示 logo 与口号「构图有章，光影有法」、自适应图标解析为 `AdaptiveIconDrawable`、启动图 / 单色图标 / 关于页 logo 可解析、五档 PNG 均在 APK 内。验证结果：`:app:check` 通过（JVM 单测 30 项、lint `No issues found.`、`verifyBannedDependencies OK`）；`:app:connectedDebugAndroidTest` 真机 16/16 通过（`NavigationSmokeTest` 2 + `BrandComponentsTest` 11 + `AboutAndResourcesTest` 3，0 失败）。2.5 全局 grep：只有设备档案 / 课程 / 机型兼容文案命中「一加 11」，图标 / 启动图 / 品牌 SVG / 主视觉 0 命中，无红色商标元素。2.6 已写 `design/mockups/README.md` 四屏逐项对照表（四屏页面本体待 tasks 6.2 / 7.6 / 13.6 / 16.6，已如实标 [ ]）。未在本轮完成的人工项：Android Studio Image Asset 安全区警告无法无头检查；真机桌面长按单色主题图标与冷启动无白屏的截图 / 录像未单独补拍（主题与启动窗口背景均为 `#0E1014`）。

## 3. 设备能力档案（device-capability-profile）

- [x] 3.1 编写 `assets/content/oneplus11.json`：按 `design.md` 决策 3 写入已核实字段（三颗镜头、视频规格、后置模式清单、影像特性、系统版本），每条事实带 `source` 字段；不写任何未核实的 ISO / 快门 / 白平衡 OEM 数值（验证：内容校验脚本通过；字段与决策 3 表格逐行核对）
- [x] 3.2 定义 `DeviceProfile` 数据模型与 `DeviceProfileCatalog`：按 `Build.MANUFACTURER` / `Build.MODEL` / `Build.DEVICE` 匹配一加 11（PHB110 / CPH2447 / CPH2449 / CPH2451）；未命中时返回 `generic` 通用档案（验证：单测覆盖四个型号 + 未知机型，字段完整）
- [x] 3.3 实现 `CameraCapabilityProbe`：读取全部后置摄像头的 `CameraCharacteristics`（`SENSOR_INFO_SENSITIVITY_RANGE`、`SENSOR_INFO_EXPOSURE_TIME_RANGE`、`CONTROL_AE_COMPENSATION_RANGE/STEP`、`CONTROL_AWB_AVAILABLE_MODES`、`LENS_INFO_AVAILABLE_FOCAL_LENGTHS`、`LENS_INFO_AVAILABLE_APERTURES`、`SCALER_AVAILABLE_MAX_DIGITAL_ZOOM`、`REQUEST_AVAILABLE_CAPABILITIES`、`FLASH_INFO_AVAILABLE`），探测失败回退档案并标"未探测"（验证：用伪造 Characteristics 的单测覆盖区间映射；真机打印探测结果并与系统相机专业模式滑块端值对照）
- [x] 3.4 实现档案合并规则"数值范围以探测为准、叙事与模式清单以档案为准"（`DeviceCapabilityResolver`），输出 `ResolvedCapabilities`（含 `supportsRaw`、`supportsProMode`、`lensFocalEquivalents` 等布尔 / 区间字段）（验证：单测覆盖一加 11 完整能力、通用机型缺 RAW、探测失败三种情况）
- [x] 3.5 课时适配层：根据 `ResolvedCapabilities` 决定每课可见性与降级文案（如不支持长曝光时 L2-05 标"你的机型暂无此模式，可看原理与替代方案"），不支持项不可标记完成但可阅读（验证：`LessonAvailabilityResolver` 单测；通用机型上打开 L2 模块显示降级提示）
- [x] 3.6 首启设备识别与自检向导：检测到一加 11 时提示"已为一加 11 编排课程"；其它机型走"三问向导"（品牌 / 是否支持专业模式 / 是否有 2x 镜头）生成通用档案；向导结果写 DataStore 可重跑（验证：仪器测试覆盖一加 11 与通用两条首启路径）
  - 完成备注（2026-12-25，一加 11 PHB110 / Android 16 验证）：3.1 `assets/content/oneplus11.json`（schemaVersion 1；6 条 `sources`；三镜头 main / ultra_wide / telephoto、2x 与 20x 变焦、10 条视频规格、18 个后置模式、10 项影像特性、2 条争议记录与编辑注记，每条事实带 `source`）与校验脚本 `tools/verify-profile.mjs`（Node ≥18，校验字段 / 来源存在 / `design.md` 决策 3 三表值 / 禁止未核实 OEM 数值）完成，`node tools/verify-profile.mjs` 输出 `verify-profile OK: 3 颗镜头、18 个后置模式、10 项影像特性、10 条视频规格，来源齐全、无未核实 OEM 数值。`；档案不写 `referenceRanges`（决策 3：不写未核实 OEM 数值），超广角等效焦距 14mm 为 115° 换算并标 `focalLengthVerified=false`（界面显示「未验证」），长焦只写 46–48mm 区间（`focalLengthEquivalentMm=null`），`hasOis` 仅主摄标 true。3.2 `DeviceProfile` / `DeviceProfileCatalog` / `DeviceProfileJson` 完成：`Build.MANUFACTURER` + `Build.MODEL` / `Build.DEVICE` 忽略大小写匹配 PHB110 / CPH2447 / CPH2449 / CPH2451（真机 `Build.DEVICE=OP591BL1` 亦已入库），未命中返回 `generic` 通用档案；单测覆盖四型号 + 未知机型 + 通用档案。3.3 `CameraCapabilityProbe` 完成：读取全部后置摄像头的 `SENSOR_INFO_SENSITIVITY_RANGE` / `SENSOR_INFO_EXPOSURE_TIME_RANGE` / `CONTROL_AE_COMPENSATION_RANGE` 与 `STEP` / `CONTROL_AWB_AVAILABLE_MODES` / `LENS_INFO_AVAILABLE_FOCAL_LENGTHS` / `LENS_INFO_AVAILABLE_APERTURES` / `SCALER_AVAILABLE_MAX_DIGITAL_ZOOM` / `REQUEST_AVAILABLE_CAPABILITIES` / `FLASH_INFO_AVAILABLE` / `SENSOR_INFO_PHYSICAL_SIZE`，`CameraProbeMapper` 做区间映射（EV 范围 = steps × step、等效焦距 = 焦距 × 43.2666 / 传感器对角线，非法区间置 null 并记 warning），异常 / 无后置回退「未探测」；真机探测值（logcat `System.out: CameraCapabilityProbe …`）：camera 0 与 2：ISO 100–6400、EV −3.0..+3.0（step 0.16666667）、AWB 9 种、focal 5.59mm（≈23.6mm）/1.8，曝光范围 camera 0 为 86058–32008617550 ns、camera 2 为 78129–32057629902 ns；camera 3：focal 2.59mm（≈14.0mm）/2.2、曝光 86058–32008617550 ns；三颗均 maxZoom 10.0、RAW / manualSensor / manualPost / flash 可用，无 warning。3.4 `DeviceCapabilityResolver` 完成：数值范围探测优先；探测失败且档案无 `referenceRanges` 时置 null 并标 `UNAVAILABLE`（提示「未能读取本机参数范围，实际以系统相机为准」）；精编档案模式 / 特性清单来自档案，通用机型由探测推导（`hasUltraWide` / `hasTelephoto2x` / `supportsRaw` / 曝光上限 ≥0.5s 判长曝光 / 镜头等效焦距标注「探测」）；单测覆盖一加 11 完整能力、通用机型缺 RAW、探测失败三种情况。3.5 `LessonAvailabilityResolver` 完成：三态 `FULL` / `DEGRADED_READ_ONLY`（可读 + 替代方案、不可完成）/ `NOT_PROVIDED`（无手动参数机型 L1-02..L1-06 不提供）；L2-05 固定文案「你的机型暂无此模式，可看原理与替代方案」并给长曝光替代方案；`DeviceProfileScreen`（路由 `device_profile`，从「我的 → 设备档案与能力」进入）展示档案名 / 探测状态与提示 / 参数范围 / 能力概览 / 镜头（未验证标注）/ 特色模式 / 每课适配与替代方案；单测 6 项。3.6 `DeviceSetupStore`（独立 DataStore 文件 `device_setup`；JVM 用 `InMemoryDeviceSetupStore`）、`DeviceSetupFlow`（三问：品牌 / 是否支持专业模式 / 是否有 2x 镜头；spec 文字中的超广角与特色模式由探测与 `ResolvedCapabilities` 补齐，差异记在 `DeviceSetupFlow.kt` KDoc）、`DeviceSetupScreen` / `GouyingAppRoot` 首启闸门与「我的 → 重新运行设备自检」完成：一加 11 命中精编只展示确认页（「已为一加 11 编排课程」+ 徽标「一加 11 · 精编课程已适配」）不分叉向导，其它机型走三问 + 结果页并可预填重跑（取消 / 重新回答）；旧 `NavigationSmokeTest` / `AboutAndResourcesTest` 通过 `SeedCompletedDeviceSetupRule` 预置已完成记录（复用同一 `AppContainer.deviceSetupStore`）。验证：`:app:check` 通过（JVM 单测 64 项 / 11 个测试类、lint `No issues found.`、`verifyBannedDependencies OK`）；`:app:assembleDebug` / `:app:compileDebugAndroidTestKotlin` 通过；真机 `:app:connectedDebugAndroidTest` 23/23 通过（`DeviceFirstLaunchTest` 1 + `DeviceSetupWizardTest` 4 + `DeviceCapabilitiesInstrumentedTest` 2 + 原有 `NavigationSmokeTest` 2 + `BrandComponentsTest` 11 + `AboutAndResourcesTest` 3，0 失败）；`node tools/verify-profile.mjs` 通过；品牌 grep 复查「一加 / 哈苏」只出现在设备档案 / 首启与关于文案 / 测试中，`brand/` 与图标 / 启动图 / 主视觉 0 命中。未在本轮完成的人工项：真机探测值与一加系统相机专业模式滑块端值的人工对照；`verify-profile.mjs` 暂未挂入 Gradle `check`（tasks 5.3 统一接入内容校验任务）。

## 4. 本地数据与隐私（local-data-privacy）

- [ ] 4.1 建 Room 数据库 `gouying.db` 版本 1：按决策 9 建 8 张表（`lesson_progress`、`experiment_cards`、`practice_folders`、`practice_items`、`practice_versions`、`critiques`、`provider_configs`、`drill_results`）及 DAO、外键、索引（`practice_items.folderId`、`critiques.itemId/groupId`）（验证：DAO 仪器测试增删改查；`exportSchema = true` 生成 schema JSON 入库）
- [ ] 4.2 DataStore 偏好存储：主题（固定深色）、云端发送模式（每次确认 / 仅 Wi-Fi / 始终允许）、提示隐藏项、震动开关、动效开关、课程内容版本（验证：单测读写与默认值）
- [ ] 4.3 应用私有存储路径约定：`filesDir/practice/<folderId>/<itemId>.jpg`、`filesDir/thumbs/…`、`filesDir/cards/…`；缩略图生成（长边 320px）与磁盘配额提示（验证：单测路径与目录创建；存储不足时给出清理入口而非崩溃）
- [ ] 4.4 "我的"页数据去向说明页：逐项列出数据产生位置、存放位置、是否联网、权限用途、云端点评发送内容（压缩图 + 练习上下文，不含 EXIF/GPS）（验证：页面文案逐条对照 `local-data-privacy/spec.md` 场景勾对）
- [ ] 4.5 "清除全部数据"：二次确认后删除 Room 数据、练习文件、缩略图、实验卡、DataStore（可选保留或清除 Key 配置）、重置课程进度；操作不可撤销但有确认层（验证：仪器测试清除后目录与库表为空、首启状态恢复）
- [ ] 4.6 导出：练习文件夹导出 zip（照片 + `params.json` + 点评记录 JSON，**不含 API Key、不含 `provider_configs`**），经 SAF `ACTION_CREATE_DOCUMENT` 写用户选定位置；单张照片导出走 MediaStore（验证：仪器测试校验 zip 内无 Key 字段；导出文件可在系统文件管理器打开）
- [ ] 4.7 隐私自查清单：无 `android.permission.ACCESS_FINE_LOCATION`、无广告 ID 调用（`AdvertisingIdClient`）、无崩溃上报；日志宏禁用图片数据输出；飞行模式全功能可用（验证：静态 grep 检查 + 真机飞行模式运行第 6–13 组核心路径）

## 5. 内容管线与课程校验（learning-path 内容侧）

- [ ] 5.1 定义 `curriculum.json` Schema（JSON Schema 草稿）与内容包结构 `assets/content/curriculum.json`：模块、课时（`id`、标题、所属模块、目标、步骤数组、口诀、任务、自检卡、关联练习模板）、五种课时类型（`VARIABLE_LAB` / `MODE_GUIDE` / `LIGHTING` / `POST_EDIT` / `SELF_CHECK`）（验证：Schema 文件提交；校验脚本可运行）
- [ ] 5.2 编写构建期 / CI 校验脚本 `tools/verify-content.mjs`（Node ≥18）：校验每课必填字段、`MODE_GUIDE` 条目 ≥3 个适用场景且 ≥2 条避坑、`VARIABLE_LAB` 必填变量与档位、禁止出现未核实 OEM 固定数值（关键词表：ISO 50–3200 类写法 / "大师模式"必修条目）、引用的 `lessonId` / `templateId` 必须存在、每课必须有 `selfCheck`（验证：脚本对样例内容返回 0；故意破坏一个字段返回非 0 并指出位置）
- [ ] 5.3 把校验脚本接入 Gradle `check` 依赖任务（验证：`./gradlew check` 在内容错误时失败）
- [ ] 5.4 写入模块 1 十节课（L1-01..L1-10）完整内容，按决策 11 表格的每课核心变量与产出，文案遵守"先操作、再原理、最后口诀"+ 每课自检卡（验证：`verify-content` 通过；人工评审逐课对照 spec `pro-mode-lab` 勾对）
- [ ] 5.5 写入模块 2 十三节课（L2-01..L2-11 模式图鉴 + L2-12 场景决策助手 + L2-13 同场对比作业），每个模式条目包含：一句话定义、适用场景（≥3）、不适用与避坑（≥2）、一加 11 入口与规格（带来源标记）、三步操作、配套练习、与相邻模式对比（验证：`verify-content` 通过；抽样检查 L2-05 长曝光、L2-06 XPAN、L2-04 慢动作的规格数字均来自 `oneplus11.json`）
- [ ] 5.6 写入模块 3 十节课（L3-01..L3-10）与 8 类器材图鉴（反光板、LED 补光灯、闪光灯、柔光附件、三脚架 + 遥控、CPL、RGB 棒灯、零成本 DIY），每件器材含作用、适用场景、优缺点、新手优先级；四套布光方案（窗边人像、逆光人像与黄金时刻、美食静物、夜景街头）（验证：`verify-content` 通过；每件器材"对比"字段齐全）
- [ ] 5.7 写入模块 4 十节课（L4-01..L4-10）与模块 5 八个练习模板（如"同一杯咖啡 3 张不同 ISO""白平衡冷暖对比"等），后期课程以 ColorOS 相册编辑器工具为主线且每课带"在你的相册里找找看"自检卡（验证：`verify-content` 通过；对照 `post-processing-course/spec.md` 勾对）
- [ ] 5.8 写入 7 天默认入门路径（D1–D7 任务映射到具体 `lessonId` 与练习模板）与"内容版本号 `contentVersion = 1`"（验证：`verify-content` 通过；单测加载路径后所有引用可解析）
- [ ] 5.9 实现 `ContentRepository`：从 assets 加载 `curriculum.json` + `oneplus11.json`，解析为领域模型，版本升级只替换 assets 并按 `lessonId` 保留 Room 进度（验证：单测加载与版本升级后进度保留；损坏 JSON 时给出友好错误页不崩溃）

## 6. 学习路径与首页（learning-path）

- [ ] 6.1 实现课时状态机：`LOCKED / AVAILABLE / IN_PROGRESS / COMPLETED / SKIPPED_BY_SELFCHECK`；随进度解锁下一课；自检卡选"没找到 / 和我的不一样"记为 `deviceNote` 并允许跳过（验证：状态机单测覆盖各转移；仪器测试中完成一课自动解锁下一课）
- [ ] 6.2 首页实现：顶部品牌（构影 + 口号）、继续学习卡（进度条）、7 天路径横向可滑、今日任务（3 条可勾任务）、底部导航（验证：Compose UI 测试断言关键文本与可点性；真机截图对照 `design/mockups/gouying-screens.html` 第 01 屏）
- [ ] 6.3 课程页（模块 → 课时列表）：模块 1–5 分组、每课显示类型图标与完成状态、已解锁 / 未解锁视觉区分（验证：UI 测试覆盖 5 个模块标题与计数）
- [ ] 6.4 课时详情页：步骤流（先操作 → 再原理 → 口诀）、自检卡交互、完成按钮、关联实验台 / 练习模板的直达入口（验证：UI 测试跑完一个 `VARIABLE_LAB` 课时与一个 `MODE_GUIDE` 课时；`SELF_CHECK` 跳过路径）
- [ ] 6.5 进度与统计：总进度、各模块完成率、学习连续天数（仅本地计算）、"重置进度"入口（验证：单测统计口径；清除数据后统计归零）

## 7. 三分屏变量实验台（pro-mode-lab）

- [ ] 7.1 定义 `SplitPaneEngine` 接口与共享数据模型（`Frame` 源、三档 `VariableValues`、`EngineKind = SIM | LIVE`、`SplitPaneState`）（验证：接口单测可构造状态）
- [ ] 7.2 实现 `VariablePlanGenerator`：由探测区间生成三档（ISO 对数 1/3 档、快门对数 1/3 档、EV 按 `AE_COMPENSATION_STEP`、白平衡五档相对或 K 档、对焦近 / 主体 / 远三档）；超出范围截断并注明（验证：单测覆盖一加 11 探测值、窄区间通用机型、探测失败回退）
- [ ] 7.3 实现同帧模拟引擎 `SplitPaneSimulator`（默认）：冻结一帧最新预览（YUV→线性 RGB，长边 ≤720px），按 `design.md` 决策 4 对 B / C 格应用曝光增益、ISO 增益 + 噪声模型、白平衡 R/B 通道增益（K 低于基准 → 偏冷蓝，高于 → 偏暖黄）、对焦距离模糊（验证：单测断言 EV +1 亮度提升约 2 倍、ISO 增益后噪声方差增大、K 低时 B 通道相对 R 升高；真机拖 ISO 滑条三格即时刷新且 B 噪声明显、C 更亮更糊）
- [ ] 7.4 实现实时实拍引擎 `SplitPaneLiveTripleShot`：Camera2 Interop，锁定 AE / AWB / AF，连续提交三次拍照请求按目标参数（`SENSOR_SENSITIVITY` / `SENSOR_EXPOSURE_TIME` / `COLOR_CORRECTION_MODE=TRANSFORM_MATRIX` + gains / `LENS_FOCUS_DISTANCE`），总耗时目标 ≤1.2s；前后帧差超阈值判手机移动 → 丢弃并提示重拍（验证：真机三种变量各跑一次，三格标"实时"且画面构图一致；故意晃动手机触发重拍提示）
- [ ] 7.5 实现慢门 / 运动场景的"实时取景演示"路径（不冻结帧，直接展示拖影），并按能力降级：无 RAW / 无手动控制机型隐藏对应滑块（验证：真机 L1-03 快门课运动物体拖影可见；通用档案下 L1-02 对应档位隐藏并显示原因）
- [ ] 7.6 实现实验台页面：三列 / 三行切换、基准格"基准"角标、每格"实时 / 模拟"徽标 + 模拟脚注"模拟为近似效果，最终以实时实拍为准"、变量滑条锁定其余参数（锁定条："只改 ISO"）、"实时对比 / 保存实验卡"按钮（验证：UI 测试断言徽标与脚注存在；真机对照 mockup 第 02 屏；截图核验无裁切）
- [ ] 7.7 实现 `ExperimentCardComposer`：合成三格 PNG（横 / 竖两版式）+ 参数标签 + 来源徽标，写 `filesDir/cards/` 与 `experiment_cards` 表，可存入指定练习文件夹；导出到系统相册（验证：仪器测试校验输出尺寸与标签；单测断言记录字段）
- [ ] 7.8 实现辅助线与构图课的单取景 + 辅助线开关 + 实景闯关（L1-08）：三分 / 黄金分割 / 水平仪 / 中心四种；闯关题"把主体放到右上交点"由指导层判定（验证：真机完成一题绿色反馈；失败显示偏离方向；单测判定规则）
- [ ] 7.9 实现参数速查页（L1-10 产出）：按场景（人像 / 夜景 / 风光 / 美食 / 运动 / 街拍）给出起步参数卡片，数值来源为探测范围相对表述（验证：内容校验通过；无写死的 OEM 固定值）

## 8. 模式图鉴课程（creative-modes-course）

- [ ] 8.1 模式详情页（`MODE_GUIDE` 类型）：定义 / 适用场景 / 避坑 / 一加 11 入口与规格（带"官方规格"来源标记） / 三步操作 / 相邻模式对比表 / 练习入口（验证：UI 测试渲染 L2-05 与 L2-06 两页；逐项对照 spec `creative-modes-course` 场景）
- [ ] 8.2 实现场景决策助手（L2-12）："我想拍 X → 用哪个模式"问答流（对象、动静、光线、想要效果四问），输出首选模式 + 次选 + 理由 + 入口路径（验证：单测决策表覆盖 ≥12 个场景组合；真机走完"夜晚车流"→ 长曝光 + 三脚架）
- [ ] 8.3 实现同场对比作业（L2-13）：同一场景用两种模式各拍一张 → 进入练习文件夹对比页（如夜景模式 vs 专业模式低 ISO 慢门），显示参数差异表与端侧可测指标（验证：真机完成一组夜景对比；对比页渲染参数表）
- [ ] 8.4 视频类模式（电影 / 慢动作 / 延时 / 多景录像）的界面内说明与"用系统相机拍摄 → 回到构影导入并记录参数"流程（App 内不实现录像，避免范围膨胀）（验证：单测导入路径；真机导入一条视频文件仅记录元数据与缩略图）

## 9. 光影工坊（lighting-course）

- [ ] 9.1 实现布光示意图组件 `LightingDiagram`（Compose Canvas 或本地 SVG 渲染）：俯视图 + 侧视图、可拖动光源角度（0–360°）、主光 / 补光 / 主体 / 相机位置标记、实时显示"主光来自左前方 45°"（验证：UI 测试滑条拖动后角度文本更新；真机对照 L3-01 / L3-06 示意图无裁切）
- [ ] 9.2 实现器材图鉴与对比页（L3-05）：8 类器材卡片（作用 / 适用场景 / 优缺点 / 新手优先级 / 是否推荐先买），支持"对比模式"最多三件并排（验证：UI 测试对比三件；内容校验通过）
- [ ] 9.3 实现四套布光方案页（L3-06..L3-09 内的方案卡）：窗边自然光人像、逆光人像与黄金时刻、美食静物侧逆光、夜景街头找光；每套给参数起点与 EV 建议（逆光 EV +0.7~+1.3 等相对表述）与示意图（验证：UI 测试每套方案含示意图与参数卡）
- [ ] 9.4 实现"四格补光对比"实验（L3-10）：无补光 / 白纸反光 / LED 柔光 / 直闪 四格实拍模板（2×2 网格），拍摄后进入对比页显示各格参数与亮度 / 色温端侧指标（验证：真机完成四格拍摄与对比；亮度指标方向正确）

## 10. 后期修图教室（post-processing-course）

- [ ] 10.1 后期工具教程页（`POST_EDIT` 类型）：每件工具五行卡（作用 / 何时用 / 调多少 / 过度症状 / 练手任务），Cover ColorOS 编辑器全部工具：裁剪旋转视角矫正、曝光对比度高光阴影、色温色调自然饱和度、锐化清晰度暗角、虚化、消除笔、人像美颜、滤镜与 AI 调色（验证：UI 测试渲染 L4-02 / L4-03 / L4-06 三页；内容校验通过）
- [ ] 10.2 万能三步流程页（L4-01）与后期三原则（验证：页面内容对照 spec `post-processing-course`）
- [ ] 10.3 "直出 vs 修后"对比作业（L4-09）：导入原片 + 在系统相册修图后导入成片 → 放入 `practice_versions` 同组，对比页左右滑动比较（验证：真机完成一组，对比滑块可用）
- [ ] 10.4 选学页（L4-10 Snapseed / Lightroom Mobile）：仅文字说明与要点，不集成第三方编辑器（验证：页面存在且无外链跳转依赖）
- [ ] 10.5 后方处理自检卡统一处理：ColorOS 13–16 版本差异导致找不到某工具时，用户可标"没找到 / 和我的不一样"并跳过，记为内容界面差异（验证：自检卡交互测试；标记后该课可完成）

## 11. 自由练习（free-practice）

- [ ] 11.1 练习文件夹 CRUD：新建（名称、目标、备注、封面）、命名、删除（二次确认）、列表（按更新时间倒序）；从课程 / 模板一键创建文件夹（验证：DAO 与 UI 测试；仪器测试删除确认路径）
- [ ] 11.2 照片进入文件夹三条路径：App 内 AI 相机拍摄自动入库、系统照片选择器（Photo Picker）导入、SAF 导入；导入时读取 EXIF（模式 / 焦段 / ISO / 快门 / WB / EV / 方向）并映射到 `practice_items` 字段，缺失字段留给手动补录（验证：仪器测试 Photo Picker 返回 Uri 的导入路径；真机导入一加 11 原图后参数表字段正确）
- [ ] 11.3 变量标签：给单张照片打变量标签（ISO / 快门 / 白平衡 / EV / 焦距 / 光线 / 后期 / 其他），支持一图多标签与按标签筛选（验证：UI 测试筛选结果；DAO 查询测试）
- [ ] 11.4 八个练习模板（内容定义 + 拍摄引导页）：如"同一杯咖啡 3 张不同 ISO""白平衡冷暖对比""窗边光四格"等，模板已存在则复用 folder 或新建（验证：`verify-content` 通过；UI 测试从模板创建文件夹并看到预定格位 `shotSlot`）
- [ ] 11.5 文件夹详情页与对比视图：头图 + 封面 + 参数筛选 chips（按变量 / 模式 / 镜头）+ 照片网格（2–4 列可切）+ 多选（最多 4 张）发起"对比点评"（验证：UI 测试多选上限；真机网格长按多选）
- [ ] 11.6 练习统计页：文件夹内张数、焦段 / 模式分布、变量覆盖度（"还没练过：白平衡"）（验证：单测统计；UI 渲染）
- [ ] 11.7 文件夹导出 zip 与单张导出（复用任务 4.6）（验证：导出后内容可读、无 Key）

## 12. 端侧感知（on-device-perception）

- [ ] 12.1 集成 MediaPipe Tasks Vision 与 TFLite（GPU delegate 可用则用，否则 XNNPACK CPU）并随 APK 打包模型到 `assets/models/`：EfficientDet-Lite0（int8）、BlazeFace 短焦、DeepLab-V3 或 selfie segmenter、EfficientNet-Lite0（int8）；核对模型许可允许再分发并记录来源（验证：APK 解包确认模型在 assets；仪器测试加载全部模型成功；核对无 GMS 依赖）
- [ ] 12.2 实现 `PerceptionEngine` 接口与 `PerceptionFrame` 数据模型（时间戳、场景组、主体框列表、人脸框、前景掩码统计、平均亮度 / 直方图 / 高光溢出 / 暗部死黑、主光方向 + 置信度、色温估计、清晰度、稳定度、滚转 / 俯仰、耗时）（验证：接口可构造；用样本图单测各字段范围）
- [ ] 12.3 自研分析器（纯 Kotlin，640px 缩略图）：`LumaAnalyzer`（平均亮度、直方图、溢出 / 死黑占比、9×9 网格）、`LightDirectionEstimator`（9 方向候选，网格亮度梯度 + 人脸明暗差投票，置信度 <0.55 判"不明显"）、`ColorTemperatureEstimator`（白块法）、`BlurAnalyzer`（中心区域拉普拉斯方差）、`TiltSensor`（旋转矢量 + 陀螺仪 RMS）（验证：`LightDirectionEstimator` 合成亮度图 8 方向 + 均匀场景单测；`LumaAnalyzer` / `BlurAnalyzer` 合成图单测；真机对照真实侧光判断）
- [ ] 12.4 场景融合 `SceneFusion`（规则 + 分类 Top-3）：夜景 / 逆光 / 日落 / 美食 / 街拍 / 风光 / 室内 / 人像 / 静物 / 其他（验证：单测覆盖决策 2 的每条规则边界；真机 5 类场景各测一次记录命中）
- [ ] 12.5 调度与性能节流：`ImageAnalysis` 用 `STRATEGY_KEEP_ONLY_LATEST`，目标 640×480；检测与人脸每帧、分类每 2 帧、分割每 4 帧；合成 `PerceptionFrame` StateFlow（`distinctUntilChanged`）；连续 3 帧超 60–80ms 预算或系统过热信号 → 降 2–3fps 并在 UI 标"简化模式"（验证：真机连续运行 10 分钟记录单帧耗时分布；单测降级切换逻辑）
- [ ] 12.6 降级阶梯：完整（检测 + 人脸 + 分割 + 分类）→ 简化（检测 + 人脸 + 亮度）→ 仅传感器（水平仪 + 亮度）；模型加载失败时自动落到仅传感器并如实标注（验证：单测强制模型加载失败路径；真机 UI 显示当前感知等级）

## 13. 内置 AI 相机与实时指导（ai-camera-coach）

- [ ] 13.1 相机核心：CameraX `Preview` + `ImageAnalysis` + `ImageCapture`；镜头切换 0.6x / 1x / 2x 映射到真实物理镜头（`LensSwitcher`，回退数码变焦并标注）；EV 滑条；65:24 取景参考遮罩；辅助线开关（三分 / 黄金分割 / 水平仪 / 中心）（验证：真机切换三颗镜头成像正常、2x 为光学镜组；65:24 遮罩比例正确；EV 生效）
- [ ] 13.2 专业模式面板：手动 ISO / 快门 / 白平衡 / 对焦（数值区间来自 `ResolvedCapabilities`；不可用项置灰并说明）（验证：真机调节各参数预览可见变化；通用机型下不可用项隐藏）
- [ ] 13.3 `HintRule` 规则库 ≥ 25 条，覆盖五类优先级：稳定与清晰（拿稳 / 慢门需支撑）、构图（三分点 / 主体大小 / 贴边 / 头顶留白 / 机位 / 水平）、光线（主光方向 / 转 45° / 脸朝窗 / 逆光 + EV 或补光）、模式与参数（人像 2x / 夜景模式 / 运动快门 / 车流长曝光 / 街拍 XPAN / 美食 2x 侧逆光 / EV / ISO / WB / 焦段）、锦上添花；提示文案 ≤14 汉字（验证：每条规则单测其触发条件；文案长度断言 ≤14 字）
- [ ] 13.4 `HintArbiter` 仲裁器：帧门控（`gateFrames` 6–8 帧）、双阈值迟滞、EMA 平滑、最短显示时长、全局冷却、优先级抢占（高 ≥40 可绕过）、解除后肯定态 1.5s；同一时刻只输出 1 条主提示 + 至多 1 条次标签（验证：合成 `PerceptionFrame` 序列 30+ 用例：不闪烁、抢占、冷却、解除肯定态；真机对镜头晃动 30 秒观察无反复跳变）
- [ ] 13.5 `ReadinessScorer` 准备度 0–100：构图 35 / 光线 30 / 稳定与清晰 20 / 主体 15，EMA 平滑；≥80 且稳定约 0.8s 提示"可以拍"高亮 + 轻震动（可关）；**永不阻止按快门**（验证：单测各维度得分与阈值；真机达标触发且快门始终可用）
- [ ] 13.6 指导层渲染 `GuideOverlay`（Compose Canvas）：构图青色箭头 + 虚线目标框对齐变绿、主光琥珀虚线 + 光源图标 + 文案、逆光红色标签 + 快捷按钮、水平线回正变绿 + "端平了"；线条 1.5–2dp 带描边；动画 ≤200ms；一键隐藏（验证：快照测试各视觉元素；真机对照 mockup 第 03 屏；隐藏开关生效）
- [ ] 13.7 一键执行动作：切 1x↔2x、改 EV、切换辅助线 / 水平仪、切专业模式并带入建议初始值（夜景 ISO 400 + 快门 1/4s 提示需支撑）；涉及系统相机的建议仅显示"去一加相机里这样设置：…"（验证：真机点"切 2x"镜头切换；"切专业模式"带入参数）
- [ ] 13.8 跟着练 `DrillChallenge`：题目 = {目标条件, 规则引用, 判定窗口}，只显示相关提示，达成保持约 1s 通过并写 `drill_results`；覆盖 L1-08 闯关与至少 4 个构图 / 光线题（验证：真机完成三分点题与逆光题；单测判定）
- [ ] 13.9 拍摄入库：AI 相机快门拍摄后写入 `practice_items`（关联当前文件夹或默认收件箱），记录拍摄模式 / 镜头 / 参数（验证：仪器测试拍照写入；真机拍完在练习页可见并带参数）
- [ ] 13.10 手动"让 AI 解读这一帧"入口：点击后按 BYOK 发送一张压缩帧（若未配置 Key 显示引导去配置，不自动发送）（验证：真机未配 Key 显示引导；配 Key 后点按钮先出手动确认框）

## 14. 系统相机悬浮指导夹层（system-camera-overlay）

- [ ] 14.1 引导页 `OverlayGuideActivity`：逐步说明需要"显示在其他应用上层"与录屏授权、限制声明"只读屏幕 · 不控制相机"、延迟约 0.2–0.5s、无法代按快门；每步可拒绝并回退内置相机，拒绝后不反复弹窗（验证：真机走完权限引导；逐项拒绝后回到内置相机且不再弹窗）
- [ ] 14.2 `ScreenCaptureService` 前台服务：`foregroundServiceType="mediaProjection"`，启动后 5 秒内 `startForeground`，通知文案"仅本机内存处理" + 停止按钮；Android 14+ 每次会话走系统录屏确认、`registerCallback` 先于 `createVirtualDisplay`、每个 Intent 只创建一次 VirtualDisplay（验证：真机 Android 16 授权、通知常驻、点停止释放；旋转 / 锁屏不崩）
- [ ] 14.3 `OverlayWindow`：`TYPE_APPLICATION_OVERLAY`，`FLAG_NOT_FOCUSABLE | FLAG_NOT_TOUCH_MODAL | FLAG_LAYOUT_IN_SCREEN`，不抢焦点、不拦截触摸；悬浮胶囊与展开层，可拖动、可一键隐藏 / 暂停（验证：真机覆盖在一加系统相机上仍可操作相机全部按钮与快门；胶囊不遮快门）
- [ ] 14.4 帧管线与 `PreviewRegionCalibrator`：`ImageReader` RGBA_8888 `maxImages=2` → 节流 5 fps → 按校准区域裁剪取景区域 → 旋转到正确方向 → `PerceptionEngine` → `HintArbiter`（复用规则，文案改为指令式"在相机里切到…"）；按屏幕方向分别保存校准（验证：真机校准后主光 / 水平提示方向正确；旋转屏幕提示重新对齐并暂停分析）
- [ ] 14.5 相机在场检测与暂停：三重信号（Android 14+ 单应用共享选择一加相机、校准区域帧差静止约 2 秒、用户手动暂停）；暂停后不保留旧建议；离开相机提示"回到相机后继续"（验证：真机切到相册后暂停、切回恢复；单测帧差静止判定）
- [ ] 14.6 资源释放与无残留：`onStop` / 服务销毁 / 锁屏广播 / 离开相机超阈值 → 注销 `MediaProjection.Callback`、释放 `VirtualDisplay` 与 `ImageReader`、移除悬浮 View、`stopForeground(STOP_FOREGROUND_REMOVE)`、`stopSelf`（验证：真机操作后检查通知消失、悬浮窗消失、`adb shell dumpsys media_projection` 无残留）
- [ ] 14.7 隐私与降级：屏幕帧只在内存分析，不写文件、不进日志、不发网络；不调用云端；录屏不可用时保留"仅传感器水平仪"兜底（验证：抓包确认无网络请求；检查应用目录无屏幕帧文件；禁用录屏后水平仪可用）
- [ ] 14.8 页面内明确标注与文案审查：所有悬浮提示为指令式、无"已为你设置"等暗示可控参数的文案；界面标注"只读屏幕 · 不控制相机"（验证：全局文案审查清单；UI 测试断言标注文本存在）

## 15. BYOK 多模态大模型接入（byok-ai-provider）

- [ ] 15.1 `AiProvider` 接口与数据模型（`ProviderConfig`、`Protocol = OPENAI_COMPAT | ANTHROPIC | GEMINI`、`CritiqueRequest`、`CritiqueResponse`、`FrameInsightRequest`、`AiError` 枚举）（验证：接口单测投影）
- [ ] 15.2 `ProviderPresets`：OpenAI、Anthropic、Google Gemini、通义千问 DashScope 兼容模式、豆包火山方舟、智谱 GLM、Kimi Moonshot、MiniMax、SiliconFlow、自定义（OpenAI 兼容）；预设只固化协议 + 默认 Base URL + 示例模型名，模型名始终可编辑（验证：单测每个预设字段齐全；自定义地址强制 HTTPS 校验；HTTP 本机 localhost 例外策略明确）
- [ ] 15.3 `KeyStore`：用 Android Keystore 加密保存 API Key（AES-GCM），界面只显示 `sk-…1a2b` 式的脱敏尾号（`keyLast4`），不进日志、不进导出 zip、不进 `provider_configs` 明文字段（验证：仪器测试加密读写；导出 zip 扫描无 Key；日志检查）
- [ ] 15.4 `ImagePreparer`：按 EXIF 旋正 → 长边 ≤1568px → JPEG q≈85 sRGB → 剥离 EXIF / GPS / 设备信息 → 内存中 base64 不落临时文件（验证：单测用带 GPS 的测试图确认输出 EXIF 为空、尺寸 ≤1568；多图逐张压缩）
- [ ] 15.5 三个协议适配器：`OpenAiCompatProvider`（`POST {baseUrl}/chat/completions`、`Bearer`、`image_url` data URL、多图多个 image_url、尝试 `response_format json_object`）、`AnthropicProvider`（`POST {baseUrl}/v1/messages`、`x-api-key`、`anthropic-version: 2023-06-01`、image base64 块）、`GeminiProvider`（`POST {baseUrl}/models/{model}:generateContent?key=`、`inline_data`、`responseMimeType: application/json`）（验证：MockWebServer 回放 200 / 400 / 401 / 404 / 429 / 500 / 超时 / 非法 JSON 各一例；请求体 JSON 断言）
- [ ] 15.6 请求策略：OkHttp 连接 10s / 读取 60s / 总 70s；仅网络错误、408、5xx 指数退避重试一次（1s），4xx 不重试；同一时间只允许一个云端点评；可取消（`call.cancel()`）；不并行重复发送（验证：MockWebServer 断言重试次数与退避；取消后无回调泄漏）
- [ ] 15.7 设置页：厂商预设选择、Base URL、模型名、API Key 输入（密码框 + 脱敏显示）、"测试连接"（列出可用模型或返回鉴权结果）、发送模式（每次确认 / 仅 Wi-Fi / 始终允许）、删除配置（验证：真机测试连接通义千问与 Gemini 成功、错误 Key 返回明确 401 文案；UI 测试脱敏显示）
- [ ] 15.8 发送前确认框与数据去向：展示将发送的压缩图缩略图、目标厂商 / 模型、练习上下文、费用由厂商账号承担提示、是否含 GPS 的"已剥离"说明；用户可取消；设置"始终允许"时仍显示一次性告知（验证：真机未配 Key 时无发送入口；确认框取消后无网络请求——抓包核对）

## 16. AI 老法师点评（photo-critique）

- [ ] 16.1 `PromptBuilder`：System 提示词（20 年经验摄影师 / 不评价外貌身份 / 只输出 JSON）+ User 提示词（场景、练习上下文、每张参数、六维权重与场景微调说明、2–3 优点 / 2–3 改进含 problem / reason / fix / nextDrill、Schema）；单图 / 多图（2–4 张）/ 对比点评三套模板（验证：单测断言提示词包含权重、场景、Schema；多图按张标注标签）
- [ ] 16.2 输出 JSON Schema 与 `RubricParser`：直接解析 → 失败提取第一个平衡 `{...}` 代码块 → 仍失败发一次修复请求 → 仍失败抛 `FormatError` 回退离线；字段校验：`total` 0–100、`dimensions` 六个 key 齐全且 0–100、`improvements` 每条 `problem` 与 `fix` 非空；不满足记"建议不完整"并由端侧规则补一条标来源（验证：单测覆盖合法 JSON、代码块包裹、缺字段、超界、修复重试、二次失败回退）
- [ ] 16.3 `LocalRubricEngine` 端侧基础评分：构图（三分点位置误差、水平倾斜、主体占比、贴边、头顶留白）、光线（平均亮度 0.35–0.65 适宜区、高光溢出 / 死黑占比、逆光未补偿）、对焦与清晰（拉普拉斯、抖动）、色彩与影调（色偏、对比度、饱和度）；按可测维度权重重归一化；"主题与叙事""后期"显示"需云端 AI 或人工判断"且不计入但醒目标注；结果卡标"离线基础分"；规则建议与可测指标绑定（如"主体离最近三分点偏差约 18%"）（验证：单测覆盖各指标与建议文案；真机对同一张图离线出分与云端出分分别标注来源）
- [ ] 16.4 `CloudCritiqueService` 编排：单张点评、对比点评（本地先出参数差异表 + 可测指标差异，云端综合结论）、结果写 `critiques` 表（`engine = CLOUD` / `CLOUD_SEQUENTIAL` / `LOCAL`，记录 `provider`、`model`、`rubricVersion`）；失败 / 未配 Key / 断网回退端侧并把来源如实标注（验证：单测状态迁移；真机断网发起点评回退离线并标"离线基础分"）
- [ ] 16.5 `ResultMerger` 与 `ProgressTracker`：合并不完整云端结果与端侧补充；同一文件夹内复拍与历史对比 → 进步曲线（总分与维度趋势）；结果页注明"评分用于学习参考"（验证：单测合并规则；真机文件夹内两次点评后曲线显示两个点）
- [ ] 16.6 点评结果页 `CritiqueCard`：总分 / 等级（90–100 作品级、75–89 优秀、60–74 有潜力、<60 需重拍）、六维条、"已按夜景调整权重"标注（场景微调时）、两优点、两条"问题 → 怎么改"、下一步练习（关联课时 / 实验台跳转）、来源徽标（离线 / 云端 + 厂商模型）、置信度（验证：UI 测试渲染 mockup 第 04 屏结构；真机跳转"打开三分屏·辅助线课"成功）
- [ ] 16.7 对比点评 UI：2–4 张并排缩略图、参数差异表（模式 / 焦段 / ISO / 快门 / WB / EV）、可测指标差异条、云端综合结论（验证：真机完成一组对比点评；UI 测试多选 4 张）
- [ ] 16.8 历史与重评：点评历史列表（按文件夹 / 时间）、重新点评同一张（保留旧记录）、导出点评记录到 zip（验证：DAO 查询；真机重评保留两条记录）

## 17. 测试与验收

- [ ] 17.1 JVM 单元测试达标：`HintArbiter` 30+ 用例、`ReadinessScorer`、`LocalRubricEngine`、`RubricParser`、`PromptBuilder`、`AiProvider` 三适配器、`ImagePreparer`、`SplitPaneSimulator`、`DeviceProfile` 合并、`LightDirectionEstimator`、`CameraCapabilityProbe` 区间映射；行覆盖率基线记录（验证：`./gradlew testDebugUnitTest` 全绿；报告归档）
- [ ] 17.2 仪器测试：Room DAO 与迁移、Photo Picker / SAF 导入导出、Compose 关键页（首页 / 实验台 / 点评卡）、无障碍标签（contentDescription 覆盖核心控件）、权限拒绝路径、`ExperimentCardComposer` 输出（验证：`connectedDebugAndroidTest` 全绿）
- [ ] 17.3 内容校验与资产校验任务全部纳入 `check`：`verify-content.mjs`、权限清单核对、无 GMS / 广告 SDK 依赖检查、品牌合规 grep（验证：`./gradlew check` 通过）
- [ ] 17.4 真机验收（一加 11 · ColorOS 16 / Android 16）：三分屏模拟与实时两种引擎；0.6x / 1x / 2x 真实切换；专业模式滑块范围与探测一致；65:24 取景裁切；AI 相机各项提示与不闪烁；准备度 80 提示"可以拍"且不阻止按快门；飞行模式完整闭环；悬浮夹层授权 / 拒绝 / 切相册暂停 / 旋转 / 锁屏释放 / 通知停止 / 无残留；BYOK 通义千问 / OpenAI 兼容 / Gemini 各一次成功 + 401 / 断网 / 非法 JSON；清除全部数据（验证：按清单逐项打勾并留存截图与录屏）
- [ ] 17.5 真机验收（一加 11 · ColorOS 14 抽样）：首页、课程、三分屏、AI 相机启动；系统相机专业模式入口自检卡；悬浮夹层授权（验证：逐项通过并记录差异）
- [ ] 17.6 稳定性与温升：AI 相机连续运行 30 分钟记录帧率、单帧耗时、设备温度与掉电；触发降级阶梯时 UI 有标注（验证：记录数据与 30 分钟录屏；无崩溃 / ANR）
- [ ] 17.7 通用机型 / 降级路径：用非一加机型或模拟通用档案验证通用课程、"三问向导"、不支持项降级文案、仅传感器兜底、`ContentRepository` 损坏恢复（验证：清单逐项打勾）
- [ ] 17.8 无障碍与可读性：核心流程在 TalkBack 下可完成；对比度符合 WCAG AA（design tokens 核对）；所有交互控件 ≥48dp（验证：TalkBack 走查首页→进课→实验台→保存；Compose 测试断言尺寸）

## 18. 发布准备

- [ ] 18.1 发布构建：`release` 开启 R8 混淆与资源压缩、生成 AAB / APK、签名配置分离（不提交 keystore）；检查 APK 体积与模型 assets 占比并在说明中如实告知（验证：`./gradlew bundleRelease` 成功；`apkanalyzer` 报告体积构成）
- [ ] 18.2 首次启动隐私同意与数据去向说明页可达（无账号、无弹窗广告、无推送 solicitation）（验证：冷启动走查）
- [ ] 18.3 应用内"关于"：版本号、内容版本号、品牌 logo、口号、"无服务端 · 数据留在本机 · 大模型自带 Key 直连"说明、开源许可清单（验证：页面可达且信息正确）
- [ ] 18.4 发布说明与变更记录：记录本变更交付范围（规格 + 设计资产）、后续计划（端侧 VLM、更多机型档案）（验证：文档提交）
