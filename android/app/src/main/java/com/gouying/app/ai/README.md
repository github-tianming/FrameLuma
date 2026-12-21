# ai —— BYOK 多模态大模型接入

- 职责：`AiProvider` 接口、`OpenAiCompatProvider` / `AnthropicProvider` / `GeminiProvider`、`ProviderPresets`、`KeyStore`（Keystore 加密）、`ImagePreparer`（长边 ≤1568px、去 EXIF/GPS）。
- 约束：手机直连厂商 API；Key 不上日志、不进导出、脱敏显示；每次发送前确认（可改设置）。
- 对应：`design.md` 决策 7；`tasks.md` 第 15 组。
