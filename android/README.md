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
```

## 目录结构（tasks.md 第 1 组已落地）

```text
app/src/main/java/com/gouying/app/
├── GouyingApplication.kt   Application：创建 AppContainer
├── di/                     手动依赖注入：AppContainer / AppEnvironment / AppGraph / ScaffoldModules
├── ui/                     MainActivity、GouyingApp（五入口底部导航）、NavGraph.kt（路由表 + 快照）、theme/、screens/
├── brand/                  BrandTokens（占位接口；tasks 2.2 落地令牌与组件）
├── content/                ContentRepository（占位接口；tasks 5）
├── device/                 DeviceProfileProvider（占位接口；tasks 3）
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

## 第 1 组验证记录（2026-12-22）

在一加 11（PHB110，Android 16 / API 36）上全部通过：

- `:app:assembleDebug`、`:app:check`（含 `testDebugUnitTest`、`testReleaseUnitTest`、`lintDebug`、`verifyBannedDependencies`）
- JVM 单测 7 个用例全过：`AppContainerTest`(3)、`NavGraphSnapshotTest`(3)、`TestStackSmokeTest`(1)
- `connectedDebugAndroidTest`：`NavigationSmokeTest` 2 个用例在真机通过（五入口切换、返回键回首页）
- 真机安装启动截图见 `../design/screenshots/`（device-home / device-ai-camera / device-back-home）
- `node tools/verify-deps.mjs`：依赖报告 0 命中；lint 报告 `No issues found`

## 当前阶段说明（骨架期）

- `AppContainer` 的 `settingsStore` / `database` / `perceptionEngine` / `aiProvider` 四个槽位目前指向 `di/ScaffoldModules.kt` 中的**占位对象**（无状态、无行为），仅用于容器装配检查；真实实现分别由 tasks 4.1 / 4.2 / 12.2 / 15.1 接入替换。
- 五个一级页面为占位页（显示负责落地的任务号）；应用图标与启动图标资源由 tasks 2.1 / 2.4 落地。
- 依赖审查：`:app:verifyBannedDependencies` 已挂到 `check`；CI 可用 `node tools/verify-deps.mjs` 对依赖报告做 grep。
