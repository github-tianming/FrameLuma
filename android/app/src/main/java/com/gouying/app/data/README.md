# data —— 本地数据与仓储

- 职责：Room 数据库（`lesson_progress`、`experiment_cards`、`practice_folders`、`practice_items`、`practice_versions`、`critiques`、`provider_configs`、`drill_results`）、DataStore 偏好、`PracticeRepository`、导入导出（SAF / zip，不含 Key）。
- 约定：全部数据留在应用私有目录；无账号、无云同步；提供「清除全部数据」。
- 对应：`design.md` 决策 9；`tasks.md` 第 4 组、11.x、16.x。
