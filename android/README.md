# 构影 GOUYING · Android 工程

包名 `com.gouying.app`，Kotlin + Jetpack Compose（Material 3），`minSdk 29` / `targetSdk 36` / `compileSdk 36`。
对应的规格与任务见 `../openspec/changes/add-gouying-app/`（`proposal.md`、`design.md`、`specs/`、`tasks.md`）。

## 构建环境

| 项 | 要求 |
| --- | --- |
| JDK | 17（AGP 8.9.3 要求；本机 `E:\programFile\devEnv\jdk\17`） |
| Gradle | 8.11.1（由 Wrapper 指定，见 `gradle/wrapper/gradle-wrapper.properties`） |
| Android SDK | platform `android-36`、build-tools `35.0.0`（本机 `F:\ai-touching-toolchains\android-sdk`，写入 `local.properties`，不入库） |
| 依赖版本 | 全部锁定在 `gradle/libs.versions.toml` |

`local.properties` 是机器相关文件（已 `.gitignore`），新机器上用 Android Studio 打开或写入 `sdk.dir=...` 即可。

### ⚠️ 本机注意：中文用户名会让 Gradle 测试 worker 启动失败

本机用户目录是 `C:\Users\恩匹希`（非 ASCII）。Gradle 启动测试 worker 时会把类路径写进参数文件，中文路径会导致
`Could not find or load main class worker.org.gradle.process.internal.worker.GradleWorkerMain` /「管道正在被关闭」。
构建前请把 `GRADLE_USER_HOME`、`TEMP`、`TMP` 指到纯 ASCII 路径（本机复用 `F:\ai-touching-toolchains\gradle-home` 作为缓存）：

```powershell
$env:JAVA_HOME        = 'E:\programFile\devEnv\jdk\17'
$env:ANDROID_HOME     = 'F:\ai-touching-toolchains\android-sdk'
$env:GRADLE_USER_HOME = 'F:\ai-touching-toolchains\gradle-home'
$env:TEMP             = 'E:\workspace\photograher-teacher\.tmp'
$env:TMP              = $env:TEMP
New-Item -ItemType Directory -Force -Path $env:TEMP | Out-Null
```

## 常用命令（在 `android/` 目录下）

```powershell
# 单元测试（JVM）
.\gradlew.bat :app:testDebugUnitTest

# 调试包
.\gradlew.bat :app:assembleDebug

# 仪器测试（需连接的设备 / 模拟器）
.\gradlew.bat :app:connectedDebugAndroidTest

# 依赖审查（禁止 GMS / Firebase / 广告 / 埋点 / 崩溃上报）
.\gradlew.bat :app:verifyBannedDependencies
node tools/verify-deps.mjs

# 设备档案校验（一加 11 精编档案字段 / 来源 / 禁止未核实 OEM 数值）
node tools/verify-profile.mjs
```

## 目录结构（tasks.md 第 1–3 组已落地）

```text
app/src/main/java/com/gouying/app/
├── GouyingApplication.kt   Application：创建 AppContainer
├── di/                     手动依赖注入：AppContainer / AppEnvironment / AppGraph / ScaffoldModules
├── ui/                     MainActivity、GouyingApp（首启设备识别闸门 + 五入口底部导航）、NavGraph.kt（路由表 + 快照 + 关于页 / 设备档案路由）、screens/（含 AboutScreen / DeviceSetupScreen / DeviceProfileScreen）
├── brand/                  设计令牌（颜色 / 字号 / 间距 / 圆角 / 动效 / 主题）与 brand/components/ 通用组件
├── content/                ContentRepository（占位接口；tasks 5）
├── device/                 设备档案与能力：DeviceProfile / DeviceProfileCatalog / CameraCapabilityProbe / DeviceCapabilityResolver / LessonAvailabilityResolver / DeviceSetupStore / DeviceSetupFlow
├── camera/                 FrameSource（占位接口；tasks 13）
├── vision/                 PerceptionEngine（占位接口；tasks 12）
├── lab/                    SplitPaneEngine（占位接口；tasks 7）
├── coach/                  CoachEngine（占位接口；tasks 13）
├── overlay/                OverlayGuideController（占位接口；tasks 14）
├── critique/               CritiqueEngine（占位接口；tasks 16）
├── ai/                     AiProvider（占位接口；tasks 15）
└── data/                   GouyingDatabase / SettingsStore / PracticeRepository（占位接口；tasks 4 / 11）
```

每个业务包目录下有一份 `README.md` 说明职责与对应任务；每个包至少一个占位接口。

一加 11 精编设备档案在 `app/src/main/assets/content/oneplus11.json`，校验脚本 `tools/verify-profile.mjs`；详见 `app/src/main/java/com/gouying/app/device/README.md`。

## 第 3 组验证记录（2026-12-25）

在一加 11（PHB110，Android 16 / API 36）上全部通过：

- `:app:check` 通过：JVM 单测 64 项（11 个测试类）全过、`lintDebug` 报告 `No issues found.`、`verifyBannedDependencies OK`
- `node tools/verify-profile.mjs` 通过：`verify-profile OK: 3 颗镜头、18 个后置模式、10 项影像特性、10 条视频规格，来源齐全、无未核实 OEM 数值。`
- `:app:assembleDebug` / `:app:compileDebugAndroidTestKotlin` 通过；APK 内含 `assets/content/oneplus11.json`
- `:app:connectedDebugAndroidTest` 真机 23/23 通过（0 失败）：
  - `DeviceFirstLaunchTest` 1 项（一加 11 首启显示「已为一加 11 编排课程」+ 徽标「一加 11 · 精编课程已适配」，点「开始学习」写入 DataStore 并进入首页）
  - `DeviceSetupWizardTest` 4 项（通用机型三问向导写记录并可重跑、重跑取消返回「我的」、DataStore 持久化与清除、通用降级机型的设备档案页展示不可完成课时与替代方案）
  - `DeviceCapabilitiesInstrumentedTest` 2 项（从 assets 加载精编档案并按真机 Build 身份命中；真机 `CameraCharacteristics` 探测 + `DeviceCapabilityResolver` 合并结果）
  - 原有 `NavigationSmokeTest` 2 项 + `BrandComponentsTest` 11 项 + `AboutAndResourcesTest` 3 项继续通过（首启闸门由 `SeedCompletedDeviceSetupRule` 预置已完成记录）
- 真机探测值（logcat `System.out: CameraCapabilityProbe …`）：后置 camera 0 与 2：`ISO 100–6400`、`EV −3.0..+3.0`（step 0.16666667）、AWB 9 种、focal 5.59mm（≈23.6mm）/1.8，曝光范围 camera 0 `86058–32008617550 ns`、camera 2 `78129–32057629902 ns`；camera 3：focal 2.59mm（≈14.0mm）/2.2、曝光 `86058–32008617550 ns`；三颗均 maxZoom 10.0、RAW / manualSensor / manualPost / flash 可用、无 warning
- 品牌 grep 复查：「一加 / 哈苏」只出现在设备档案（`oneplus11.json`、`device/`）、首启 / 关于 / 占位文案与测试中；`brand/`、图标 / 启动图 / 主视觉 0 命中
- 未做的人工项：真机探测结果与一加系统相机专业模式滑块端值的人工对照（探测值已打印在 logcat，待人工打开系统相机核对）；`verify-profile.mjs` 暂未接入 Gradle `check`（内容校验统一在 tasks 5.3 接入）

设备档案内容（tasks 3.1）：`app/src/main/assets/content/oneplus11.json`（schemaVersion 1，6 条来源，三镜头 main / ultra_wide / telephoto，2x 与 20x 变焦，10 条视频规格，18 个后置模式，10 项影像特性，2 条争议记录与编辑注记）；不写 `referenceRanges`，超广角 14mm 为 115° 换算并标未验证，长焦只写 46–48mm 区间。

## 第 2 组验证记录（2026-12-25）

在一加 11（PHB110，Android 16 / API 36）上全部通过：

- `:app:check` 通过：JVM 单测 30 项全过（原有 7 项 + `GouyingTokensTest` 10 项 + `BrandComponentsLogicTest` 13 项）、`lintDebug` 报告 `No issues found.`、`verifyBannedDependencies OK`
- `:app:assembleDebug` 通过；APK 内含 `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}` 五档 `ic_launcher.png`（48/72/96/144/192）、`mipmap-anydpi-v26/ic_launcher.xml`、`assets/brand/gouying-logo.svg`、`drawable-nodpi/gouying_logo.png`
- `:app:connectedDebugAndroidTest` 真机 16/16 通过（0 失败）：
  - `NavigationSmokeTest` 2 项（五入口切换、返回键回首页）
  - `BrandComponentsTest` 11 项（`HintChip` / `ReadyRing` / `GuideArrow` + `LightMarker` / `ParamSlider` / `SplitPaneTriple` 三列与三行 / `CritiqueCard` 加载态与完整态 / `SelfCheckCard` / `StepFlow` / `ModeBadge` + `FolderCard` + `ExperimentCard`）
  - `AboutAndResourcesTest` 3 项（关于页 logo 与口号、自适应图标解析为 `AdaptiveIconDrawable` 与启动图 / 单色图标 / logo 资源可解析、APK 内五档 PNG 校验）
- 首次真机安装会触发 ColorOS「安装增强防护」确认页（右上角 ⋮ → 开始深度扫描 → 继续安装），需人工点一次；随后 UTP 自动安装测试 APK 并运行
- 未做的人工项：Android Studio Image Asset 安全区警告无法在无头环境检查（安全区按 66dp 圆计算：前景最大半径 ≈30.3dp < 33dp）；真机桌面长按单色主题图标与冷启动无白屏的截图 / 录像未单独补拍；组件「快照」为结构 / 交互语义断言，非像素比对

品牌资源（tasks 2.1 / 2.4）：`app/src/main/res/drawable/ic_launcher_{foreground,background,monochrome}.xml`、`res/mipmap-anydpi-v26/ic_launcher.xml`、`res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png`、`res/drawable/splash_icon.xml`、`res/drawable-nodpi/gouying_logo.png`、`app/src/main/assets/brand/gouying-logo.svg`。四屏实现对照见 `../design/mockups/README.md`。

## 第 1 组验证记录（2026-12-22）

在一加 11（PHB110，Android 16 / API 36）上全部通过：

- `:app:assembleDebug`、`:app:check`（含 `testDebugUnitTest`、`testReleaseUnitTest`、`lintDebug`、`verifyBannedDependencies`）
- JVM 单测 7 个用例全过：`AppContainerTest`(3)、`NavGraphSnapshotTest`(3)、`TestStackSmokeTest`(1)
- `connectedDebugAndroidTest`：`NavigationSmokeTest` 2 个用例在真机通过（五入口切换、返回键回首页）
- 真机安装启动截图见 `../design/screenshots/`（device-home / device-ai-camera / device-back-home）
- `node tools/verify-deps.mjs`：依赖报告 0 命中；lint 报告 `No issues found`

## 当前阶段说明（骨架期）

- `AppContainer` 的 `settingsStore` / `database` / `perceptionEngine` / `aiProvider` 四个槽位目前指向 `di/ScaffoldModules.kt` 中的**占位对象**（无状态、无行为），仅用于容器装配检查；真实实现分别由 tasks 4.1 / 4.2 / 12.2 / 15.1 接入替换。
- 设备相关槽位（`deviceProfileCatalog` / `cameraCapabilityProbe` / `deviceSetupStore` / `deviceCapabilityResolver` / `lessonAvailabilityResolver`）已在 tasks 第 3 组接入真实实现；无 `androidContext` 的 JVM 环境回退为空目录、`UnavailableCameraCapabilityProbe` 与 `InMemoryDeviceSetupStore`。
- 首启先经过设备识别闸门：一加 11 显示精编确认页并点「开始学习」，其它机型走三问向导生成通用档案；完成后进入主界面，可在「我的」打开设备档案或重新运行设备自检。
- 五个一级页面仍为占位页（显示负责落地的任务号；「我的」已增加关于入口与设备档案入口）；应用图标与启动图标资源由 tasks 2.1 / 2.4 落地。
- 依赖审查：`:app:verifyBannedDependencies` 已挂到 `check`；CI 可用 `node tools/verify-deps.mjs` 对依赖报告做 grep。
