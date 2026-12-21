# vision —— 端侧视觉感知

- 职责：`PerceptionEngine`、MediaPipe 检测 / 分类 / 分割、自研分析器（亮度、主光方向、色温、清晰度、稳定度）、`SceneFusion`、调度节流与降级阶梯。
- 约束：不依赖 Google Play 服务（国行 ColorOS 无 GMS），模型随 APK 打包在 `assets/models/`。
- 对应：`design.md` 决策 2；`tasks.md` 第 12 组。
