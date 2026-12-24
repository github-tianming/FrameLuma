# di —— 手动依赖注入

- 职责：`AppContainer`（应用唯一依赖容器，在 `GouyingApplication.onCreate` 创建）、`AppEnvironment`（环境抽象，含 `androidContext`，便于 JVM 单测）、`AndroidAppEnvironment`、`AppGraph`（只读视图契约）、`ScaffoldModules`（骨架阶段占位槽位）。
- 设备槽位（tasks 第 3 组已接入真实实现）：`deviceProfileCatalog`（从 assets 加载 `content/oneplus11.json`，失败回退空目录）、`cameraCapabilityProbe`（Android 用 `AndroidCameraCapabilityProbe`，JVM 用 `UnavailableCameraCapabilityProbe`）、`deviceSetupStore`（`DataStoreDeviceSetupStore` / `InMemoryDeviceSetupStore`）、`deviceCapabilityResolver`、`lessonAvailabilityResolver`。
- 约定：不引 Hilt，不提供全局可变 Service Locator；依赖一律通过容器只读单例暴露。
- 对应：`design.md` 决策 1；`tasks.md` 1.3 / 3.x（后续 4 / 12 / 15 组替换数据库 / 感知引擎 / AI 适配器占位槽位）。
