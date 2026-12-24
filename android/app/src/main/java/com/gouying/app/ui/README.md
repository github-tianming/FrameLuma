# ui —— Compose 页面与路由

- 职责：`MainActivity`、`GouyingApp`（首启设备识别闸门：加载 / 设备识别页 / 主外壳）、`NavGraph.kt`（`AppDestination` 路由表、`GouyingNavHost`、`GouyingDeviceDependencies`、关于页与设备档案路由）、`screens/`（一级入口页面 + `AboutScreen` / `DeviceSetupScreen` / `DeviceProfileScreen`）。
- 约定：五个入口为 首页 / 课程 / AI 相机（中央圆形高亮）/ 练习 / 我的；后续新增页面一律挂到 `NavGraph.kt`；页面依赖由 `GouyingDeviceDependencies` 注入，便于仪器测试用假身份与隔离 DataStore 覆盖首启路径。
- 对应：`design.md` 决策 1 / 10；`tasks.md` 1.4（占位页面）、3.5 / 3.6（设备档案页与首启向导）、6.2、7.6、13.6、16.6（真实页面）。
