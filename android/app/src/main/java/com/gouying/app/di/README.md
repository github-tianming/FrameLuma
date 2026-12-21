# di —— 手动依赖注入

- 职责：`AppContainer`（应用唯一依赖容器，在 `GouyingApplication.onCreate` 创建）、`AppEnvironment`（环境抽象，便于 JVM 单测）、`AppGraph`（只读视图契约）、`ScaffoldModules`（骨架阶段占位槽位）。
- 约定：不引 Hilt，不提供全局可变 Service Locator；依赖一律通过容器只读单例暴露。
- 对应：`design.md` 决策 1；`tasks.md` 1.3（后续 4 / 12 / 15 组替换占位槽位）。
