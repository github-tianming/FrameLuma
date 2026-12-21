# overlay —— 系统相机悬浮指导夹层

- 职责：`OverlayGuideActivity`、`ScreenCaptureService`（mediaProjection 前台服务）、`OverlayWindow`（系统悬浮窗）、`PreviewRegionCalibrator`、相机在场检测与资源释放。
- 约束：不抢焦点、不拦截触摸；界面必须标注「只读屏幕 · 不控制相机」；提示文案一律为指令式。
- 对应：`design.md` 决策 6；`tasks.md` 第 14 组。
