# ui —— Compose 页面与路由

- 职责：`MainActivity`、`GouyingApp`（Scaffold + 五入口底部导航）、`NavGraph.kt`（`AppDestination` 路由表与 `GouyingNavHost`）、`theme/`（骨架期最小主题）、`screens/`（一级入口页面）。
- 约定：五个入口为 首页 / 课程 / AI 相机（中央圆形高亮）/ 练习 / 我的；后续新增页面一律挂到 `NavGraph.kt`。
- 对应：`design.md` 决策 1 / 10；`tasks.md` 1.4（占位页面）、6.2、7.6、13.6、16.6（真实页面）。
