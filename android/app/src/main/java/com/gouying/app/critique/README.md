# critique —— AI 老法师点评

- 职责：`LocalRubricEngine`（端侧基础分）、`CloudCritiqueService`（云端点评编排）、`PromptBuilder`、`RubricParser`、`ResultMerger`、`ProgressTracker`。
- 约定：结果卡必须标注来源（离线基础分 / 云端 + 厂商模型）；「评分用于学习参考」。
- 对应：`design.md` 决策 8；`tasks.md` 第 16 组。
