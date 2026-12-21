# camera —— 相机绑定与拍摄控制

- 职责：CameraX `Preview` / `ImageAnalysis` / `ImageCapture`、Camera2 Interop、`ManualCaptureController`、`LensSwitcher`、`FrameSource`。
- 约定：手动参数区间一律来自 `device` 的能力探测结果；不支持项置灰并说明。
- 对应：`design.md` 决策 1 / 4 / 5；`tasks.md` 7.4、13.1–13.2。
