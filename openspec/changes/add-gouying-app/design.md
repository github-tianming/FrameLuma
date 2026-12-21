# Design

## Context

`proposal.md` 说明了为什么做，`specs/` 定义了可验收的行为。这里记录落地方案、平台限制与取舍。先把决定架构的事实摆出来：

1. **产品是"教学 + 相机"的重交互应用。** 三分屏实验台、实时取景叠加层、专业模式滑块、悬浮窗 + 录屏分析，依赖 Camera2 / CameraX、MediaProjection、前台服务、窗口管理与传感器融合——这些用原生 Android（Kotlin + Compose）最稳，跨平台方案（Flutter / React Native）在相机帧处理器与悬浮层上会额外引入桥接成本与兼容风险。
2. **首发设备是一加 11（国行 ColorOS 13 → 16，无 GMS）。** 不能依赖 Google Play 服务动态下载的 ML Kit 非捆绑模型；端侧感知必须自带模型与运行时。MediaPipe Tasks Vision（`com.google.mediapipe:tasks-vision`）与随 APK 打包的 `.task` / `.tflite` 模型完全在本地运行，不依赖 GMS，满足要求。
3. **用户已确认的两项方向**：
   - AI 相机 = **内置 AI 相机为主 + 一加系统相机悬浮指导夹层为辅**。
   - 大模型 = **通过大模型厂商的多模态 API 接入（用户自带 Key，手机直连厂商）**；构影不运营服务器，离线端侧评分兜底。
4. **一加 11 的官方规格可核实，但 OEM 界面细节不可全信。** 镜头、模式清单、视频规格有官方规格页 / 官方功能清单支撑；系统相机专业模式的精确滑块范围、部分版本是否提供"大师模式"等无法从官方材料核实，不能写成固定数值。
5. **调研过的同类开源项目**（见文末"参考项目与借鉴"）验证了"端侧感知 + 单条提示仲裁 + 准备度评分 + 用户自带 API Key"这些做法可行；它们普遍缺系统课程、三分屏变量实验与文件夹化练习闭环，正是构影的差异点。

## Goals / Non-Goals

**Goals**

- 无服务端：核心闭环（课程、三分屏、内置 AI 相机、端侧评分、练习文件夹、悬浮夹层）在飞行模式下全部可用。
- 实时指导全部端侧完成：分析帧率 4–8 fps、不阻塞 30 fps 取景，连续 30 分钟不过热停取景。
- 三分屏实验"看到即真实"：模拟格如实标注，实时模式用真实相机参数三连拍 / 切换物理镜头验证。
- 教学正确性：所有一加 11 固定规格有官方来源；未能核实的 OEM 参数用相对表述与自检卡处理。
- 云端点评是"可选增强"：未配置 Key、断网、失败时无缝回退离线评分，且从不伪装来源。
- 品牌与界面统一：一套 Logo / 图标 / 海报 / 设计令牌 / 取景层组件。

**Non-Goals**

- iOS、Web 端；账号、社区、排行榜、云同步。
- 视频剪辑；专业视频录制（4K60 / 8K 等，引导用户用一加自带相机，构影只教怎么用）。
- 把 VLM 权重打进 APK（体积与分发不可行；BYOK 云端已满足，日后可另开变更接端侧小模型）。
- 逐机型精编课程（除一加 11 外走"运行时探测 + 三问向导"的通用课程）。
- 重写或拦截一加系统相机（不允许也不可行）。

## Decisions

### 决策 1：应用架构与模块划分

单 Android 应用模块，包名 `com.gouying.app`，按职责分包；`minSdk 29`（Android 10）、`targetSdk 36`、Kotlin 2.x、Jetpack Compose（Material 3）。构建用 Gradle Version Catalog 统一锁版本。

```text
com.gouying.app
├── ui/            Compose 页面：home / learn / lab / practice / coach / overlay-guide / settings
├── brand/         设计令牌（颜色、字号、圆角、间距）与组件：HintChip、GuideArrow、ReadyRing、LightMarker、SplitPaneTriple、ParamSlider、CritiqueCard…
├── content/       curriculum.json 加载、内容校验、课时状态机输入
├── device/        DeviceProfile、DeviceProfileCatalog（oneplus11.json）、CameraCapabilityProbe
├── camera/        CameraX 绑定、Camera2 Interop、ManualCaptureController、LensSwitcher、FrameSource
├── vision/        PerceptionEngine 接口、MediaPipe 检测/分类/分割、LumaAnalyzer、LightDirectionEstimator、BlurAnalyzer、SceneFusion、TiltSensor
├── lab/           SplitPaneEngine（Simulator + LiveTripleShot）、ExperimentCardComposer
├── coach/         HintRule 集、HintArbiter（帧门控/迟滞/冷却）、ReadinessScorer、DrillChallenges、InfoOverlayRenderer
├── overlay/       ScreenCaptureService（mediaProjection 前台服务）、OverlayWindow、PreviewRegionCalibrator、CameraUiPresenceDetector
├── critique/      LocalRubricEngine、CloudCritiqueService、PromptBuilder、RubricParser（JSON 提取/修复/校验）、ResultMerger、ProgressTracker
├── ai/            AiProvider 接口、OpenAiCompatProvider、AnthropicProvider、GeminiProvider、ProviderPresets、KeyStore、ImagePreparer
├── data/          Room（entities / dao / migrations）、PracticeRepository、DataStore 设置、导入导出（SAF / zip）
└── di/            手动依赖注入（应用规模不引 Hilt 也可；若引入仅用 Hilt）
```

**替代方案**：多模块 Gradle 拆分（core / vision / ai / app）。当前由单人 / 小团队推进，单模块 + 清晰分包已足够；等 `vision` 与 `ai` 需要独立测试或被其它应用复用再拆。

### 决策 2：端侧感知栈（不依赖 GMS）

- **运行时**：MediaPipe Tasks Vision + TFLite（GPU delegate 可用则用，否则 XNNPACK CPU）。
- **随 APK 打包的模型**（总量约 12–16 MB，均在 assets）：
  - 目标检测：EfficientDet-Lite0（int8，COCO 类别：人、杯、瓶、食物、猫狗、车、屏幕等）——主体框与常见物体。
  - 人脸检测：BlazeFace（短焦）——人脸框与相对大小。
  - 图像分割：DeepLab-V3（通用，粗粒度）或 selfie segmenter（有人物时）——前景主体掩码，仅用于"贴边 / 占比 / 主体-背景分离"判断。
  - 图像分类：EfficientNet-Lite0（ImageNet 1000 类）→ 映射到构影场景组（风光 / 城市 / 美食 / 室内 / 街拍 / 植物 / 动物等）。
- **自研分析器**（纯 Kotlin，跑在 640px 缩略图上）：
  - 亮度：平均亮度、直方图、高光溢出占比、暗部死黑占比、动态范围粗估；9×9 网格亮度用于光向梯度。
  - 主光方向：9 方向（含"不明显"）候选，由"网格亮度梯度方向"与"人脸左右 / 上下明暗差"投票融合，输出置信度；低于 0.55 一律判"不明显"。
  - 色温估计：白块法（剔除高光与纯黑像素后的均值色偏）→ 偏暖 / 中性 / 偏冷 + 粗估 K + 置信度。
  - 清晰度：中心区域拉普拉斯方差；稳定度：陀螺仪 / 加速度 RMS 抖动；滚转与俯仰来自旋转矢量传感器。
- **场景融合**（规则 + 分类器得分）：例如 夜景 = 平均亮度低 ∧ 暗部占比高；逆光 = 高光占比 ≥ 3% ∧ 主体（或人脸）平均亮度 < 0.6 × 背景亮度；日落 = 偏暖色温 ∧ 天空高亮 ∧ 有地平线；美食 = 分类 Top-3 命中食物类 ∧ 主体占画面 25% 以上；街拍 = 室外 ∧ 同时检出人与建筑 / 车辆。
- **分析节流**：CameraX `ImageAnalysis` 用 `STRATEGY_KEEP_ONLY_LATEST`，目标分辨率 640×480；目标检测与人脸每帧，分类每 2 帧，分割每 4 帧，合成一个 `PerceptionFrame`（StateFlow，`distinctUntilChanged` 后给指导层与准备度）。8 Gen 2 上目标分析预算 ≤ 60–80 ms/帧；连续 3 帧超预算或系统发过热信号 → 降到 2–3 fps 并提示"简化 / 降温"。

**替代方案**：ML Kit 非捆绑模型（subject segmentation / face）——依赖 Google Play 服务下载模型，国行 ColorOS 无 GMS 直接不可用，否决。仅用自研 OpenCV 式分析——便宜但没有主体 / 场景语义，指导层会退化成只有水平仪，否决。

### 决策 3：一加 11 设备档案（可核实事实 + 未验证项处理）

**固定写入 `oneplus11.json` 的事实（官方来源）**

| 项目 | 规格 |
| --- | --- |
| 机型代号 | PHB110（国行）、CPH2447 / CPH2449 / CPH2451 |
| 主摄 | 索尼 IMX890，5000 万，1/1.56"，单像素 1.0µm，f/1.8，等效 24mm，84° FOV，6P，OIS，PDAF；5000 万高像素模式 |
| 超广角 | 索尼 IMX581，4800 万，1/2"，f/2.2，115° FOV，6P，AF，支持 3.5cm 微距 |
| 人像长焦 | 索尼 IMX709，3200 万，1/2.74"，f/2.0，2 倍光学变焦（等效约 46–48mm），49° FOV，RGBW，6P，AF |
| 变焦 | 2 倍光学，最高 20 倍数码 |
| 视频 | 8K@24、4K@30/60、1080p@30/60、720p@30/60；慢动作 1080p@240、720p@240/480；电影模式 4K@30；延时 4K@30 与 1080p@30；多景录像 1080p@30；EIS/OIS |
| 后置模式 | 照片、视频、夜景、专业、全景、人像、延时摄影、慢动作、超级文本、电影、长曝光、多景录像、移轴、XPAN、扫一扫、萌拍、AI 证件照、自动微距 |
| 影像特性 | 13 通道多光谱传感器、哈苏自然色彩、TurboRAW HDR、RAW / RAW+、10-bit 色彩、XPAN 65:24（黑白 / 彩色两种格调） |
| 芯片 / 内存 | 骁龙 8 Gen 2；8 / 12 / 16GB RAM（以实际机型为准） |
| 系统 | 国行首发 ColorOS 13（Android 13），官方支持升级至 ColorOS 16（Android 16） |

**冲突与未验证项的处理**

- 超广角视场角：官方规格为 115°，部分评测写 150° → **取 115°**。
- 2 倍长焦等效焦距：评测写 46mm，Wikipedia 写 48mm → 写"**约 46–48mm（2 倍光学变焦）**"。
- 系统相机专业模式的 ISO / 快门 / 白平衡滑块范围、评测中出现的"ISO 50–3200"等数字无法从一加官方资料核实 → **不写进课程固定数值**。课程用"拖到最冷 / 最暖两端""拉到最低 / 最高档"等相对表述；内置相机的滑块范围一律来自运行时 `CameraCharacteristics` 探测；每节课附"对照你的相机界面"自检卡（用户可点"没找到 / 和我的不一样"，记为界面差异并可跳过）。
- "大师模式"在一加 11 不同 ColorOS 版本上的入口与定义未核实 → 不列为必修条目；若用户自检时选择"我的相机里有大师模式"，仅在"参数速查"里作为可选进阶提示出现。
- 相册编辑（ColorOS 13–15 官方说明）：裁剪旋转、虚化、消除笔、美颜、AI 调色、滤镜、调节（曝光 / 对比度 / 高光 / 阴影 / 饱和度 / 色温 / 色调 / 锐化 / 清晰度 / 暗角等）有官方依据；ColorOS 16 可能改名或合并 → 自检卡兜底。

**运行时探测**：`CameraCapabilityProbe` 读取所有后置摄像头的 `CameraCharacteristics`：`SENSOR_INFO_SENSITIVITY_RANGE`、`SENSOR_INFO_EXPOSURE_TIME_RANGE`、`CONTROL_AE_COMPENSATION_RANGE/STEP`、`CONTROL_AWB_AVAILABLE_MODES`、`LENS_INFO_AVAILABLE_FOCAL_LENGTHS`、`SCALER_AVAILABLE_MAX_DIGITAL_ZOOM`、`REQUEST_AVAILABLE_CAPABILITIES`（RAW）、`FLASH_INFO_AVAILABLE`、`LENS_INFO_AVAILABLE_APERTURES`，再与档案合并：**数值范围以探测为准，叙事与模式清单以档案为准**；探测失败回退档案并标注"未探测"。

### 决策 4：三分屏变量实验台

**布局**：默认三列（左 A 基准 / 中 B 调低 / 右 C 调高），可切三行；三格共享一个 `Frame` 源与坐标映射，保证构图完全一致；每格叠加 `参数标签 + 实时/模拟徽标`，基准格带"基准"角标。

**双引擎**（都实现 `SplitPaneEngine`）：

1. **同帧模拟（默认，滑条即时响应）**：进入实验台时冻结一帧最新预览（YUV → 线性 RGB，长边 ≤ 720px）。以基准帧为输入，对 B / C 格应用物理近似变换：
   - 曝光 / EV：线性光下乘 `2^Δev`，高光软肩压缩防止硬截断；
   - ISO：在线性光下 `gain` 放大 + 亮度 / 色度噪声模型（散粒噪声 `σ∝√gain` + 读出噪声常数），1/3 档步进；
   - 白平衡：按目标 K 相对基准色温计算 R / B 通道增益（K 低 → 画面偏冷蓝，K 高 → 偏暖黄）；档位受探测范围限制，探测不到则用相对五档；
   - 对焦：按"对焦距离"对中心 / 边缘区域施加半径不同的高斯 / 圆盘模糊（近似景深，不是物理精确，只用于让用户看到"清晰位置在移动"）。
   - 模拟格必须显示"模拟"徽标与脚注"模拟为近似效果，最终以实时实拍为准"。
2. **实时实拍（真实相机参数）**：用 Camera2 Interop 在锁定 AE / AWB / AF 的前提下，按目标参数连续提交 3 次拍照请求（`SENSOR_SENSITIVITY`、`SENSOR_EXPOSURE_TIME`、`COLOR_CORRECTION_MODE=TRANSFORM_MATRIX` + gains、`LENS_FOCUS_DISTANCE`），或对焦距课切换真实物理镜头（0.6x 超广 / 1x 主摄 / 2x 人像）；总耗时目标 ≤ 1.2 秒；三格标"实时"。若画面差异过大（前后帧差 > 阈值 → 判定手机移动），丢弃并提示重拍。
   - 限制说明：单摄传感器同一时刻只能一个曝光 / 对焦设置，三格"实时"本质是快速三连拍，不是同时曝光；因此要求画面相对静止，慢门课与运动场景改用实时取景演示拖影（不冻结）。
3. **辅助线与构图课**不走三分屏，用单取景 + 辅助线开关 + 实景闯关（"把主体放到右上交点"），由指导层批改。

**变量档位生成**：由探测范围 `[min,max]`（ISO / 曝光时间 / EV / 色温）生成对数或 1/3 档等距的三档（基准取中间或课程指定值），如 ISO：基准 = 最低档，B = 低+2 档，C = 低+4 档（超出范围则截断并注明）；白平衡：基准中性，B 最冷端，C 最暖端。

**实验卡**：`ExperimentCardComposer` 把三格（或三行）与参数标签、基准说明、来源徽标合成 PNG，写入练习库；元数据写入 `experiment_cards` 表并关联课时。

**替代方案**：三摄同时各拍一格（超广 / 主摄 / 长焦各一个参数）——三颗镜头规格不同（传感器、光圈、视角不同），会引入不受控变量，违背"控制变量"，否决。

### 决策 5：实时指导与提示仲裁（AI 相机）

```text
CameraX Preview ──► ImageAnalysis (640px, KEEP_ONLY_LATEST) ──► PerceptionEngine ──► PerceptionFrame
SensorManager (rotation vector / gyro) ─────────────────────────────┘                      │
                                                                                           ▼
HintRule[] ──► 候选(条件成立帧数/强度) ──► HintArbiter ──► 主提示(1) + 次标签(0..1) ──► GuideOverlay (Compose Canvas)
                                                │
                                                └──► ReadinessScorer ──► ReadyRing 0–100
```

- **提示规则 `HintRule`**：`category`、`priority`（100 稳定/画面失败 > 80 水平与构图 > 60 光线 > 40 模式与参数 > 20 锦上添花）、`gateFrames`（默认 6–8 分析帧，约 1 秒）、`minDisplayMs`（默认 1500）、`cooldownMs`（默认 2500）、`text(ctx)` ≤ 14 个汉字、`anchor`（主体框 / 三分点 / 水平线 / 画面边缘）、`actions`（如 `EV+0.7`、`切 2x`、`打开人像模式`）。
- **迟滞**：每条规则用双阈值（进入阈值 > 解除阈值）；指标用 EMA（α≈0.3）平滑，避免边界抖动。例：主体中心与最近三分点距离 > 画面 12% 才提示"移到三分点"，< 6% 判定达标。
- **仲裁**：每帧先更新候选；若当前提示仍成立，保持不切，除非出现更高优先级候选且（当前已显示 ≥ `minDisplayMs` 或优先级高 ≥ 40）。当前提示条件解除 → 切肯定态（"位置很好 ✓"）1.5 秒 → 进入全局冷却 2.5 秒（紧急级可绕过）。
- **优先级类别**：稳定与清晰（"拿稳，靠住墙或栏杆"、"慢门需要支撑"）；构图（三分点 / 黄金分割 / 主体大小 / 贴边 / 头顶空间 / 机位高低 / 水平）；光线（主光方向、"转 45° 让光从侧前方来"、"让脸朝向窗"、逆光 + EV / 补光）；模式与参数（人像 → 2x 人像模式；夜景 → 夜景模式；运动 → 高速快门 / 慢动作；车流流水 → 长曝光 + 三脚架；街头 → XPAN；美食 → 2x 靠近 + 侧逆光；EV / ISO / WB / 焦段建议）。
- **视觉语法**（借鉴 FrameAI 的"目标框 + 箭头 + 对齐变绿"）：
  - 构图：青色实线箭头从主体当前框指向目标位置 + 虚线目标框（落在三分点上），对齐后目标框变绿闪一下；
  - 主光：琥珀色虚线 + 光源图标 + 一行"主光来自左上方"；逆光时额外显示红色系"逆光"标签 + 快捷按钮；低置信度不画；
  - 水平：屏幕中线水平线，回正变绿 + 文字"端平了"。
- **可拍准备度 `ReadinessScorer`**：构图 35（主体是否在三分点 / 水平 / 大小与留白）、光线 30（平均亮度、过曝 / 死黑、逆光是否已补偿）、稳定与清晰 20、主体 15（是否检出主主体）；EMA 平滑；≥ 80 且稳定持续约 0.8 秒 → "可以拍" 高亮 + 轻震动（可关）。不阻止按快门。
- **跟着练 `DrillChallenge`**：每题为 `{ 目标条件, 使用哪条规则, 判定窗口 }`，只显示相关提示；达成条件保持约 1 秒即通过，记入练习。
- **一键执行**：内置相机可执行的动作——切镜头（1x↔2x）、改 EV、切换辅助线 / 水平仪、切到专业模式并带入建议初始值（如夜景：ISO 400、快门 1/4s 提示需支撑）；系统相机相关建议只展示为"去一加相机里这样设置"。

**替代方案**：像 ai-photo-coach 那样把全部指标汇总成"82 分"再自动倒计时拍照——没有参数控制与可解释性，新手仍学不会；构影只保留准备度提示，不自动拍。

### 决策 6：系统相机悬浮指导夹层

**组件**：`OverlayGuideActivity`（权限引导、取得 `MediaProjection` 的 result Intent）→ `ScreenCaptureService`（前台服务，`foregroundServiceType="mediaProjection"`，Android 14+ 需 `FOREGROUND_SERVICE_MEDIA_PROJECTION` 权限、启动后 5 秒内调用 `startForeground`、创建 VirtualDisplay 前先 `registerCallback`，每个 Intent 只允许 `createVirtualDisplay` 一次）→ `OverlayWindow`（`TYPE_APPLICATION_OVERLAY`，`FLAG_NOT_FOCUSABLE | FLAG_NOT_TOUCH_MODAL | FLAG_LAYOUT_IN_SCREEN`，不抢焦点、不拦截触摸）→ 复用 `vision` 感知与 `coach` 仲裁。

**数据流**：`MediaProjection` → `ImageReader`（RGBA_8888，`maxImages=2`，`VirtualDisplay` 镜像）→ 节流到 5 fps 并由 `PreviewRegionCalibrator` 裁剪出用户校准的取景区域 → 旋转到正确方向 → `PerceptionEngine` → `HintArbiter`（复用同一套规则，文案改成"在相机里切到…"的指令式）→ 悬浮 `GuideOverlayView`（胶囊 + 展开层）。

**平台限制与对策**

| 限制 | 对策 |
| --- | --- |
| 不能控制另一应用的相机参数、不能代按快门 | 文案一律写成用户操作指令；界面标注"只读屏幕 · 不控制相机"；引导用内置相机获得可执行操作 |
| 录屏每次会话需用户确认（Android 14+），通知常驻 | 每次启动都走系统确认；前台服务通知写明"仅本机内存处理"并提供停止按钮；拒绝后引导用内置相机 |
| 不能通过 API 知道当前前台是不是相机 | 三重信号：① Android 14+ 引导用户在系统弹窗选择"仅共享单个应用 → 一加相机"（离开相机后捕获区域为空 / 全黑）；② 校准区域连续约 2 秒几乎无变化（帧差阈值）→ 暂停分析并提示"回到相机后继续"；③ 用户可手动暂停。暂停只是停止分析、不保留旧建议 |
| 旋转屏幕 / 分辨率变化 | 按方向分别保存校准区域；未校准的方向提示重新对齐并暂停分析 |
| 延迟（编码 / 复制约 100–300ms） | 首次引导明确说明"比内置相机慢约 0.2–0.5 秒，适合找机位与构图，抓拍自己把握"；不用于按快门计时 |
| 悬浮窗权限 / 通知权限被拒 | 明确说明不可用并保留内置相机路径，不反复弹窗 |
| 内存泄漏与残留录屏 | `onStop` / 服务销毁 / 锁屏广播 / 离开相机超阈值 → 注销 `MediaProjection.Callback`、释放 `VirtualDisplay` 与 `ImageReader`、移除 WindowManager View、`stopForeground(STOP_FOREGROUND_REMOVE)`、`stopSelf` |
| 隐私 | 屏幕帧仅在内存里转 Bitmap 分析，不写文件、不进日志、不发网络；不调用云端；统计结果只存内存 |

**替代方案**：用无障碍服务读取系统相机 UI 文本 / 控件 → 需要高风险的无障碍权限，且仍无法读取取景画面，否决。只做传感器水平仪不做画面分析 → 达不到"构图 / 光线方向指导"，已保留为离线兜底（录屏不可用时水平线仍可用）。

### 决策 7：BYOK 多模态大模型接入

**接口**：

```kotlin
interface AiProvider {
    val protocol: Protocol            // OPENAI_COMPAT | ANTHROPIC | GEMINI
    suspend fun testConnection(cfg: ProviderConfig): ConnectionTestResult
    suspend fun critique(req: CritiqueRequest): CritiqueResponse   // 或直接抛映射后的 AiError
    suspend fun analyzeFrame(req: FrameInsightRequest): FrameInsight
}
```

- **预设**：OpenAI、Anthropic、Google Gemini、通义千问（DashScope 兼容模式）、豆包（火山方舟）、智谱 GLM、Kimi（Moonshot）、MiniMax、SiliconFlow、自定义（OpenAI 兼容）。预设只固化协议、默认 Base URL 与示例模型名；模型名始终可编辑（厂商模型迭代快）。
- **协议细节**：
  - OpenAI 兼容：`POST {baseUrl}/chat/completions`，`Authorization: Bearer <key>`，消息 `content: [{type:"text"}, {type:"image_url", image_url:{url:"data:image/jpeg;base64,..."}}]`；多图=多个 `image_url` 项；尽量带 `response_format: {"type":"json_object"}`（不支持则普通文本 + 解析）。
  - Anthropic：`POST {baseUrl}/v1/messages`，`x-api-key`、`anthropic-version: 2023-06-01`；图片块 `{type:"image", source:{type:"base64", media_type:"image/jpeg", data}}`；多图=多个 image 块 + 文本标签。
  - Gemini：`POST {baseUrl}/models/{model}:generateContent?key=<key>`，`contents[].parts[] = {inline_data:{mime_type:"image/jpeg", data}}` + `{text}`；要求 `responseMimeType: application/json`（模型支持时）。
- **图片预处理 `ImagePreparer`**：按 EXIF 方向旋正 → 缩放到长边 ≤ 1568px → JPEG q≈85 → sRGB → 剥离 EXIF / GPS / 设备信息；内存中 base64，不落临时文件。多图逐张压缩。
- **请求策略**：OkHttp，连接 / 读取 / 总超时分别 10s / 60s / 70s；仅对网络错误、408、5xx 自动重试一次（指数退避 1s），4xx 不重试；同一时间只允许一个进行中的云端点评；可取消（`call.cancel()`）；不并行重复发送同一请求。
- **响应解析 `RubricParser`**：先直接解析 → 失败则提取第一个平衡的 `{...}` 代码块 → 仍失败用一次修复请求（"你上次的输出无法解析为 JSON。只输出符合以下 Schema 的 JSON…"）→ 仍失败抛 `FormatError` 回退离线。字段校验：`total` 0–100、`dimensions` 六个 key 齐全且分数 0–100、`improvements` 每条必须有非空 `problem` 与 `fix`；不满足记为"建议不完整"，由端侧规则补一条并标注来源。
- **Prompt（节选，完整版随 `assets/prompts/` 交付）**：

  System：
  > 你是一位有 20 年经验的专业摄影师和摄影老师，正在给手机摄影初学者批改作业。你说话直接、具体、可执行，不堆术语；每条批评都给出"怎么改"。你不评价人物外貌、年龄、身份，不做身份识别；只依据照片里看得见的内容，不确定时降低 confidence。你只输出 JSON。

  User（文本 + 图片）：
  > 场景类型：{scene}；练习上下文：{variableTag / 对比组信息}；每张参数：{params}。
  > 评分维度与权重（总分 100）：构图 {25}、光线 {25}、色彩与影调 {15}、对焦与清晰 {15}、主题与叙事 {10}、后期 {10}。{若场景为夜景/人像等，附权重调整说明}
  > 要求：1) 2–3 条优点，必须具体到画面里的位置 / 元素；2) 2–3 条改进，每条含 problem、reason、fix（任何可执行动作：站位、角度、焦段、参数、光线、后期）；3) nextDrill 是一个可立刻做的练习；4) 只输出以下 Schema 的 JSON：{schema}

- **输出 Schema**：

```json
{
  "total": 0,
  "scene": "portrait | landscape | street | night | food | still | other",
  "dimensions": [
    {"key": "composition", "score": 0, "comment": ""},
    {"key": "light", "score": 0, "comment": ""},
    {"key": "color", "score": 0, "comment": ""},
    {"key": "focus", "score": 0, "comment": ""},
    {"key": "story", "score": 0, "comment": ""},
    {"key": "post", "score": 0, "comment": ""}
  ],
  "strengths": ["", ""],
  "improvements": [
    {"dimension": "composition", "problem": "", "reason": "", "fix": "", "lessonId": "L1-08"}
  ],
  "nextDrill": "",
  "confidence": 0.0
}
```

- **对比点评**：2–4 张图按"图A / 图B / 图C"顺序随文本发送，文本含每张参数与变量标签；输出额外要求 `comparison: {best: "A", rankingReason, variableEffectOk: bool, keep: "A"}`；模型不支持多图（400 / 415）时自动退化为逐张单图点评（`comparisonMode: "sequential"`），不重复请求同一张。
- **Key 存储**：`EncryptedSharedPreferences`（MasterKey 在 Android Keystore，AES256-GCM）；Room 只存 `providerId / protocol / baseUrl / model / keyLast4`；`android:allowBackup="false"`，`dataExtractionRules` 排除敏感存储；日志拦截器不得打印 Authorization 头（OkHttp 自定义 `Interceptor` 仅记录路径、状态码、耗时）。
- **费用与隐私**：设置里"每次确认 / 仅 Wi-Fi / 始终允许"；确认框显示厂商、模型、图片数量与压缩尺寸、是否含练习上下文；不发送设备标识、位置、账号（也没有）；提示费用由用户厂商账户承担。
- **错误映射**：401/403 → Key 无效或无权限；404 → 模型名 / 地址错；429 → 限流或额度不足；400（多图不支持 / 内容策略）→ 对应降级；超时 / 网络 → 离线回退；解析失败 → 格式异常。

**替代方案**：内置统一代理服务转发厂商请求——违反"无服务端"，且引入 Key 托管与费用问题，否决。APK 打包端侧 VLM——2–3GB 权重不进 APK，对 12GB 内存的一加 11 也吃力，暂不做（保留将来作为可选能力包）。

### 决策 8：评分口径与端侧基础分

- **维度权重（基础）**：构图 25、光线 25、色彩与影调 15、对焦与清晰 15、主题与叙事 10、后期 10。
- **场景微调**（云端提示词中注明，界面也注明"已按夜景调整权重"）：夜景 光线 30 / 对焦清晰 20 / 色彩 10；人像 构图 20 / 光线 25 / 对焦 15 / 叙事 15；街拍 构图 25 / 叙事 20 / 光影各 15；风光 构图 25 / 光线 25 / 色彩 15；美食 构图 20 / 光线 25 / 色彩 20。
- **等级**：90–100 作品级；75–89 优秀；60–74 有潜力；< 60 需重拍。结果页注明"评分用于学习参考"。
- **端侧基础分**只对可测量维度打分：构图（主体相对三分点的位置误差、水平倾斜、主体占比、贴边、头顶留白）、光线（平均亮度落在 0.35–0.65 的适宜区、高光溢出 / 暗部死黑占比、逆光是否未补偿）、对焦与清晰（拉普拉斯清晰度、抖动）、色彩与影调（色偏幅度、对比度、饱和度估计）。总分 = 可测维度按权重重归一化；"主题与叙事""后期"显示为"需云端 AI 或人工判断"，不计入但醒目标注。结果卡片明确"离线基础分"。
- **端侧规则建议**与可测指标绑定，例如"主体离最近三分点偏差约 18%，试着右移半步""高光溢出 12%，把 EV 降 0.5 或对亮部测光""水平右倾 5°，打开水平仪回正"。
- **对比点评**：本地端侧对 2–4 张先给出参数差异表与可测指标差异（如 ISO 3200 的噪点估计更高、清晰度更低）；云端综合结论。

### 决策 9：数据模型与本地存储

Room 数据库（版本 1）：

| 表 | 关键字段 |
| --- | --- |
| `lesson_progress` | `lessonId` PK、`status`、`startedAt`、`completedAt`、`lastStep`、`deviceNote` |
| `experiment_cards` | `id` PK、`lessonId`、`variable`、`valuesJson`、`engine`（SIM/LIVE）、`imagePath`、`folderId`、`createdAt` |
| `practice_folders` | `id` PK、`name`、`coverPath`、`goal`、`note`、`templateId`、`lessonId`、`createdAt`、`updatedAt` |
| `practice_items` | `id` PK、`folderId`、`originalPath`、`thumbPath`、`source`、`capturedAt`、`mode`、`lensLabel`、`focalEq`、`zoom`、`iso`、`shutter`、`wbK`、`ev`、`exifJson`、`note`、`variableTag`、`shotSlot`（模板第几格）、`createdAt` |
| `practice_versions` | `id` PK、`itemId`、`label`（原片 / 修后 1…）、`imagePath`、`createdAt` |
| `critiques` | `id` PK、`itemId`（单张）或 `groupId`（对比组）、`engine`（LOCAL/CLOUD_SEQUENTIAL/CLOUD）、`provider`、`model`、`rubricVersion`、`total`、`dimensionsJson`、`strengthsJson`、`improvementsJson`、`comparisonJson`、`nextDrill`、`confidence`、`rawSummary`、`createdAt` |
| `provider_configs` | `id` PK、`presetKey`、`protocol`、`baseUrl`、`model`、`keyLast4`、`sendMode`、`isActive`、`lastTestOk`、`updatedAt` |
| `drill_results` | `id` PK、`challengeId`、`passed`、`photoPath`、`createdAt` |

- 照片副本存 `filesDir/practice/<folderId>/<itemId>.jpg`，缩略图 `filesDir/thumbs/…`；导出先写缓存 zip 再经 SAF 交给用户。
- 偏好（主题、发送模式、指导隐藏项、语音? 无、震动、动效）用 DataStore。
- 数据库迁移用 Room `Migration`；内容包升级不改表结构，只按 `lessonId` 保留进度。

### 决策 10：品牌视觉与设计资产

- **概念**：框（取景框 + 三分网格）= 构；光点（位于三分交点的琥珀色圆）+ 一束斜光 = 影。把"主体放在三分点上、光落在主体上"这个摄影基本功直接画进 Logo。图形语言与 AI 相机取景层的"三分点目标框 + 主光虚线"同源——看到图标就懂界面。
- **色彩**：`ink #0E1014` 背景；`surface #171A21` 卡片；`paper #F5F0E6` 文字；`light #FFB454 → #F28C28`（学习 / 重点 / 主光示意）；`guide #58C4C0`（指导 / 构图箭头 / 可交互）；`warn #FF6B5E`；`ok #6FCF97`。不采用一加红或哈苏红标元素。
- **字体**：中文无衬线（系统字体：MiSans / HarmonyOS Sans / Noto Sans SC 回退，SVG 资产用"Microsoft YaHei / PingFang SC / Noto Sans SC"栈保证 Windows 渲染）；字标"构影"用特粗黑体、收紧字距；英文 "GOUYING" 宽字距小号。
- **交付文件**（见 `design/` 目录）：
  - `design/brand/gouying-logo.svg`（主标志：图形 + 构影 + GOUYING + 口号）
  - `design/brand/gouying-app-icon.svg` + `gouying-app-icon-1024.png` + `gouying-app-icon-512.png`（应用图标 / 自适应图标前景参考）
  - `design/brand/gouying-logo-monochrome.svg`（单色白版）
  - `design/poster/gouying-poster.svg` + `gouying-poster.png`（1080×1920 主海报）
  - `design/mockups/gouying-screens.html` + `gouying-screens.png`（四个关键界面：首页学习路径、三分屏实验台、AI 相机指导、练习点评）
- **关键界面草图说明**：
  - **首页**：顶部"构影 / 构图有章，光影有法"；继续学习卡；7 天路径横向可滑；今日任务；底部五入口。
  - **三分屏实验台**：顶部"只改 ISO"锁定条；中间三列（ISO 100 基准 / ISO 800 / ISO 3200，各带"实时/模拟"徽标）；底部变量滑条与"实时对比 / 保存实验卡"。
  - **AI 相机**：全屏取景 + 三分网格（细线）+ 主体目标框与青色箭头 + 左缘琥珀色主光虚线 + 底部提示胶囊"后退半步，让主体落在右上三分点"（带"切 2x"次按钮）+ 快门周围准备度环 86 与"可以拍" + 镜头条 0.6x / 1x / 2x。
  - **练习点评**：文件夹"楼下的咖啡杯"头图 + 参数筛选 chips；照片网格；点评卡：总分 82 / 优秀、六维条（构图 / 光线 / 色彩与影调 / 对焦与清晰 / 主题与叙事 / 后期）、两条优点、两条"问题 → 怎么改"、"下一步：打开三分屏·辅助线课"。
- **取景层克制**：线条 1.5–2dp，带描边；文字 ≤ 14 字单行；动画 ≤ 200ms；同一时刻一个箭头一条主提示；一键隐藏；不遮人脸与快门。

### 决策 11：课程大纲（内容资产 `curriculum.json` 的骨架）

> 课时 id 采用 `L{模块}-{序号}`；所有涉及系统相机 / 相册的课时都带"在你的设备上找找看"自检卡。课程写作规则：先给操作，再给原理，最后给一句可记住的口诀；每课一个可完成的小任务。

**模块 1 · 专业模式实验室（三分屏变量课）**

| ID | 课时 | 核心变量 / 产出 |
| --- | --- | --- |
| L1-01 | 认识你的三颗镜头 | 0.6x（IMX581，115°）/ 1x（IMX890，24mm，f/1.8 OIS）/ 2x（IMX709，约 46–48mm，f/2.0）；"先走近，再变焦"；2x 是光学，更高是数码裁切 |
| L1-02 | ISO：噪点与亮度的交易 | 三分屏 ISO 低 / 中 / 高；能低就低；暗光先保快门再升 ISO |
| L1-03 | 快门速度：定格与流动 | 1/1000 定格奔跑 / 1/125 日常安全 / 1/15 拖影与慢门需支撑 |
| L1-04 | 白平衡：一张照片的情绪温度 | 数值 / 档位低 → 冷蓝，高 → 暖黄；找中性物做参照 |
| L1-05 | 对焦：把清晰留给谁 | AF-S / AF-C / MF；近 / 主体 / 远三格；3.5cm 微距用超广角 |
| L1-06 | 曝光补偿 EV：白加黑减 | 拍雪 / 白墙加，晚霞 / 暗背景减；逆光人像 +0.7～+1.3 |
| L1-07 | 焦距与走位：三颗镜头怎么选 | 0.6x / 1x / 2x 实拍三分屏 + 数码变焦画质提示 |
| L1-08 | 辅助线与构图 | 三分 / 黄金分割 / 水平仪 / 中心；开启关闭对比 + 实景闯关 |
| L1-09 | RAW / RAW+ 与高像素 | 大光比与精细后期才开 RAW；5000 万高像素在光线好时用；平时默认 |
| L1-10 | 参数速查与一加专业模式自查 | 对照一加系统相机【更多 → 专业】界面完成自检卡；建立自己的场景速查表 |

**模块 2 · 一加 11 模式图鉴**：L2-01 人像（1x / 2x、虚化与光斑）· L2-02 夜景（对比专业低 ISO 慢门）· L2-03 电影（4K30）· L2-04 慢动作（1080p240 / 720p480）· L2-05 长曝光（车水马龙 / 行云流水 / 光绘）· L2-06 XPAN（65:24 黑白 / 彩色）· L2-07 移轴 · L2-08 全景 · L2-09 延时摄影（4K30 / 1080p30）· L2-10 多景录像（1080p30）· L2-11 微距（3.5cm）· L2-12 场景决策助手 · L2-13 同场对比实验。

**模块 3 · 光影工坊**：L3-01 光的方向 · L3-02 软硬光 · L3-03 光比与补光（反光板白 / 银 / 金 / 黑）· L3-04 色温与混光 · L3-05 器材图鉴与对比（反光板、LED 补光灯、闪光灯、柔光附件、三脚架 + 遥控、CPL、RGB 棒灯、DIY）· L3-06 窗边自然光人像 · L3-07 逆光人像与黄金时刻 · L3-08 美食 / 静物侧逆光 · L3-09 夜景街头找光 · L3-10 四格补光对比实验。

**模块 4 · 后期修图教室**：L4-01 后期三原则与万能三步流程 · L4-02 二次构图（裁剪 / 旋转 / 视角矫正）· L4-03 影调（曝光 / 对比度 / 高光 / 阴影）· L4-04 色彩（色温 / 色调 / 饱和度 / 自然饱和度）· L4-05 细节（锐化 / 清晰度 / 暗角）· L4-06 消除笔与虚化 · L4-07 人像精修（美颜 / 虚化）· L4-08 滤镜与 AI 调色 · L4-09 直出 vs 修后对比作业 · L4-10 选学：Snapseed / Lightroom Mobile。

**模块 5 · 自由练习**：主题文件夹 · 同题多拍 · 练习模板（8 个）· 对比视图 · 老法师点评（离线基础分 + 云端多模态）· 复拍与进步曲线 · 统计与导出。

**7 天入门路径（默认）**：D1 认识三颗镜头 + 拍 3 张不同焦段；D2 ISO 三分屏 + 3 张不同 ISO；D3 快门 + 白平衡；D4 EV + 辅助线闯关；D5 人像模式（2x）+ 窗边光；D6 夜景模式 vs 专业模式同场对比；D7 一张照片修三版 + 对比点评。

### 决策 12：测试策略

- **单元测试（JVM）**：`HintArbiter`（门控 / 迟滞 / 冷却 / 抢占 / 不闪烁，用合成 PerceptionFrame 序列，目标 30+ 用例）；`ReadinessScorer`；`LocalRubricEngine`；`RubricParser`（合法 JSON、代码块包裹、缺字段、超界、修复重试）；`PromptBuilder`（单图 / 多图 / 场景权重）；`AiProvider` 三个适配器用 MockWebServer 回放 200 / 400 / 401 / 404 / 429 / 500 / 超时 / 非法 JSON；`ImagePreparer`（缩放、去 EXIF、方向）；`SplitPaneEngine` 模拟参数变换（曝光增益 / 噪声 / 色温方向：K 低 → B 通道相对升高）；`DeviceProfile` 合并与课程适配；`LightDirectionEstimator`（合成亮度图 8 方向 + 均匀场景）；`CameraCapabilityProbe` 区间映射（用假 Characteristics）。
- **仪器测试**：Room DAO 与迁移；Photo Picker / SAF 导入导出；Compose 关键页面（首页、实验台、点评卡）与无障碍标签；权限拒绝路径；`ExperimentCardComposer` 输出尺寸与标签。
- **内容校验（构建期脚本）**：`curriculum.json` Schema 校验（每课字段齐全、模式条目 ≥3 适用场景 ≥2 避坑、无未验证的固定 OEM 数值、引用的 `lessonId` / `templateId` 存在）；`oneplus11.json` 来源字段齐全。
- **真机手工清单（一加 11 · ColorOS 16 / Android 16，另抽 ColorOS 14）**：三分屏模拟与实时两种引擎；0.6x / 1x / 2x 真实切换；专业模式滑块范围与探测一致；65:24 取景裁切；AI 相机各项提示与不闪烁；准备度 80 提示"可以拍"、不阻止按快门；飞行模式完整闭环；悬浮夹层授权、拒绝、切相册暂停、旋转、锁屏释放、通知停止、无残留；BYOK 通义千问 / OpenAI 兼容 / Gemini 各一次成功 + 401 / 断网 / 非法 JSON；清除全部数据。低端 / 非一加设备至少验证通用课程与降级路径。

### 风险 / Trade-offs

| 风险 | 影响 | 缓解 |
| --- | --- | --- |
| 端侧感知在低端机 / 长时间使用后掉帧、发热 | 指导变慢、耗电 | 分帧调度（检测每帧、分类每 2 帧、分割每 4 帧）；降级阶梯（完整 → 简化 → 仅传感器）；过热降帧并在 UI 标注；30 分钟实测纳入验收 |
| 三分屏"模拟"被误当成真实效果 | 教学误导 | 每格强制"模拟 / 实时"徽标 + 脚注；结论卡引导切实时对比；模拟只做物理近似并写清近似范围 |
| 实时三连拍期间画面移动 / 被摄体移动 | 三格构图不一致 | 帧差检测 → 丢弃并提示重拍；快门课等运动主题只走实时取景 |
| 悬浮夹层被系统相机界面改版或防截屏影响 | 分析区域错位或全黑 | 校准框由用户对齐；帧差静止检测暂停；离开相机即暂停；文案说明限制；内置 AI 相机为完整替代 |
| 用户误以为悬浮夹层能改系统相机参数 | 失望 / 差评 | 引导、界面、文案三处标注"只读屏幕 · 不控制相机"；建议统一为指令式 |
| 厂商 API 变更 / 模型改名 / 限流 / 费用 | 云端点评失败 | 模型名可编辑；预设可自定义 Base URL；错误映射清晰；失败不扣离线功能；只对瞬时错误重试一次 |
| Key 泄露 | 用户损失 | Keystore 加密存储、不上日志、不进导出、确认框只显示脱敏尾号、自定义地址强制 HTTPS |
| 课程内容随 ColorOS 版本过时 | 用户找不到入口 | 每课自检卡可标记"界面差异"并跳过；课程内容独立 `contentVersion` 可随版本更新 |
| 一加 11 规格争议（115° vs 150°、46 vs 48mm） | 教学数据被质疑 | 仅采用官方可核实值并标注来源；有争议的写区间；OEM 未核实值不写死 |

### Migration Plan

- 绿地项目：没有旧数据与旧接口需要迁移。
- 首次发布前即按 `contentVersion = 1`、Room `version = 1` 建库；后续内容升级只替换 assets 内容包并保留 `lessonId` 进度；数据库结构变化走 Room Migration。
- 云端模型配置与 Key 仅在用户主动填写时存在；升级不加新权限。

## 参考项目与借鉴

| 项目 | 做法 | 构影借鉴 | 不照搬 |
| --- | --- | --- | --- |
| [jellydn/ai-photo-coach](https://github.com/jellydn/ai-photo-coach) | React Native + VisionCamera；实时构图叠加（三分线、水平、中心、头顶空间）；按模式的规则化准备度 0–100；单句提示；80 分且稳定才倒计时自动拍 | 准备度 0–100 与"可以拍"阈值；按模式设定阈值；单句、平实的提示文案 | 不自动拍照（新手要自己按快门学习）；不依赖云端评分的占位设计 |
| [TanKKH/PhotoCoach-Android](https://github.com/TanKKH/PhotoCoach-Android) | Kotlin + Compose + CameraX；端侧检测选主主体并画箭头指向最近三分点；旋转矢量水平仪；变焦提示；**提示仲裁器**（帧门控、迟滞、冷却，一次一条）；从 Camera2 读镜头预设；**用户自带 API Key** 的 AI 扫描与模型回退 | 提示仲裁（门控 / 迟滞 / 冷却 / 优先级抢占）与"一次一条"；旋转矢量水平仪；镜头信息从 Camera2 读取；BYOK 思路与"列出可用模型"的测试连接 | 它的 AI 只看单帧做一次扫描；构影做系统课程、对比点评与最终选中"每次确认 + 本地兜底" |
| [laksh-ya/dia](https://github.com/laksh-ya/dia) | 离线 AI 助手 App；悬浮气泡 + 屏幕引导层 | 悬浮胶囊 / 引导层的交互形态参考 | 未采用端侧大模型权重，避免 2GB+ 包体与内存压力 |
| Camera Coach（Aman Sahu） | 端侧目标检测 + 多种构图引导；Camera2 专业控制；非破坏性底片 / 成片库 | 非破坏性"原片 + 修后版本"的练习库；多构图辅助线 | 它的千种胶片调色是另一个方向，不在本变更范围 |
| [FrameAI](https://devpost.com/software/frameai-wb9y82) | 在预览上画"目标框 + 箭头 + 你的画面"，对齐变绿 | 构图指导视觉语法：目标虚线框 + 箭头 + 对齐变绿 | 它依赖 USB 连接的 Python 服务端；构影全部端侧 |
| pose-coach-android-starter | 端侧姿态感知 → 可测量信号 → 微动作提示，按 ΔS 迭代 | 用可测量指标驱动提示与离线评分（每分都有依据） | 不做语音实时对话教练（范围之外） |
| [Fission-AI/OpenSpec](https://github.com/Fission-AI/OpenSpec) | 规格驱动变更：proposal / design / specs 增量 / tasks | 本变更目录结构 | — |

## 参考资料（规格与事实来源）

- 一加 11 官方规格页（OnePlus 11 5G Specs，主摄 / 超广角 / 人像镜头 / 视频规格）：<https://www.oneplus.com/lt/11/specs>
- OnePlus 11 维基百科（传感器、镜头、变焦、视频帧率、系统升级）：<https://en.wikipedia.org/wiki/OnePlus_11>
- 一加 11 后置功能清单（照片、夜景、专业、全景、人像、延时摄影、慢动作、超级文本、电影、长曝光、多景录像、移轴、XPan 等）：<http://www.d.nez.cn/shouji/post/12968.html>
- FoneArena：OnePlus 11 Hasselblad 影像系统（大师模式三种风格、XPAN 65:24、TurboRAW HDR、13 通道多光谱）：<https://www.fonearena.com/blog?p=385433>
- 腾讯新闻 / 手机中国：一加 11 影像介绍（IMX890 + IMX581 + IMX709、3.5cm 微距、XPAN 黑白 / 彩色）：<https://new.qq.com/rain/a/20230303A00V1Q00>
- 什么值得买：一加 11 拍照体验（专业模式、RAW / RAW+、长曝光、移轴、XPan）：<https://post.smzdm.com/p/a0qxlo08/>
- ColorOS 官方说明：相册与图片编辑（裁剪、滤镜、虚化、消除笔、AI 调色、美颜等）：<https://www.coloros.com/instruction/?id=919>
- OPPO 官方客服：编辑照片及影片：<https://support.oppo.com/tw/answer?aid=neu1579>
- 太平洋科技：单灯布光主光 45° 侧前上方、柔光附件、反光板补光与眼神光：<https://g.pconline.com.cn/dp/qa/4995.html>
- 太平洋科技：美食 / 静物 135° 侧逆光、手机摄影光质与色温：<https://www.pihd.cn/content/shou-ji-she-ying-guang-xiao-zen-me-da-deng-guang-bu-zhi-jiao-cheng-bi-guang-bi-keng-xin-shou-bi-bei.html>
- 什么值得买：逆光人像不黑脸（EV +0.7～+1.3、反光板白 / 银、日落前约 1 小时、太阳低于约 15°）：<https://post.smzdm.com/p/a3m38p6n/>
- 一加专业模式大白话教程（ISO / 快门 / WB / EV / AF 入门规则）：<https://h5detail.yiyouliao.com/rivers/newsfeed/1536235174142947329/ID2BEESKFULWAUQ.html>
- MediaPipe Tasks Vision（Android，端侧视觉 API，不依赖 GMS）：<https://ai.google.dev/edge/mediapipe/solutions/vision>
- Android MediaProjection（Android 14+ 每次会话授权、前台服务类型 mediaProjection）：<https://developer.android.com/media/grow/media-projection>
