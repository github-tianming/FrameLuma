# content —— 课程内容加载与校验

- 职责：加载 `assets/content/curriculum.json`、`oneplus11.json`，解析为领域模型；内容版本管理；配合 `verify-content` 脚本做内容校验。
- 现状：`assets/content/oneplus11.json`（一加 11 精编设备档案，tasks 3.1）已落地，由 `device/` 的 `DeviceProfileCatalog` 解析，`android/tools/verify-profile.mjs` 校验；`curriculum.json` 与 `verify-content.mjs` 待 tasks 第 5 组。
- 对应：`design.md` 决策 11；`tasks.md` 第 5 组（内容管线与课程校验）。
