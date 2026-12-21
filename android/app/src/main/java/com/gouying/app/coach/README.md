# coach —— 实时指导与提示仲裁

- 职责：`HintRule` 规则库、`HintArbiter`（帧门控 / 迟滞 / 冷却 / 优先级）、`ReadinessScorer`（0–100 准备度）、`DrillChallenge`（跟着练）。
- 约定：实时指导全部端侧运行，不调用云端；每条提示文案 ≤14 个汉字；永不阻止按快门。
- 对应：`design.md` 决策 5；`tasks.md` 13.3–13.8。
