# device —— 设备影像档案与能力探测

- 职责：`DeviceProfile`（一加 11 精编 + 通用档案）、`DeviceProfileCatalog`、`CameraCapabilityProbe`（读取 `CameraCharacteristics`）、`DeviceCapabilityResolver`、`LessonAvailabilityResolver`。
- 约定：只写官方可核实的一加 11 规格；未核实的 OEM 参数不写死，运行时探测兜底。
- 对应：`design.md` 决策 3；`tasks.md` 第 3 组。
