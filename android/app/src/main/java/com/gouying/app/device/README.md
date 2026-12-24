# device —— 设备影像档案与能力探测

- 职责：
  - `DeviceProfile` / `DeviceProfileJson` / `DeviceProfileCatalog` / `DeviceProfileProvider`：一加 11 精编档案（`assets/content/oneplus11.json`：三镜头、变焦、视频规格、后置模式、影像特性、争议记录）与通用档案；按 `Build.MANUFACTURER` / `Build.MODEL` / `Build.DEVICE` 忽略大小写匹配 PHB110 / CPH2447 / CPH2449 / CPH2451（含真机 `OP591BL1`），未命中返回 `generic`
  - `CameraCapabilityProbe`：读取全部后置摄像头的 `CameraCharacteristics`（ISO / 曝光 / EV / AWB / 焦距 / 光圈 / 数码变焦 / 能力 / 闪光灯 / 传感器尺寸）；`CameraProbeMapper` 做区间映射与等效焦距换算，失败回退「未探测」
  - `DeviceCapabilityResolver`：数值范围以探测为准、叙事与模式清单以档案为准，输出 `ResolvedCapabilities`（含 `supportsRaw` / `supportsProMode` / `lensFocalEquivalents` 等）；探测失败且档案无 `referenceRanges` 时置 null 并标 `UNAVAILABLE`
  - `LessonAvailabilityResolver`：课时三态可见性（`FULL` / `DEGRADED_READ_ONLY` / `NOT_PROVIDED`）与降级 / 替代文案（L1-01..L1-10、L2-01..L2-11 的课时要求目录）
  - `DeviceSetupStore` / `DeviceSetupFlow` / `CapabilityFormat`：首启确认记录（DataStore 文件 `device_setup`；JVM 用 `InMemoryDeviceSetupStore`）、三问向导（品牌 / 专业模式 / 2x 镜头）状态机、展示格式化
- 约定：只写官方可核实的一加 11 规格；未核实的 OEM 参数不写死，运行时探测兜底；超广角 14mm 为 115° 换算并标未验证，长焦只写 46–48mm 区间；一加 11 只作机型兼容说明，无红色商标元素。向导问题按 `tasks.md` 3.6（品牌 / 专业模式 / 2x 镜头），spec 文字中的超广角与特色模式由探测与 `ResolvedCapabilities` 补齐。
- 对应：`design.md` 决策 3；`tasks.md` 第 3 组；内容校验脚本 `android/tools/verify-profile.mjs`。
