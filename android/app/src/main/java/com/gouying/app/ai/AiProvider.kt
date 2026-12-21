package com.gouying.app.ai

/**
 * 多模态大模型厂商适配契约（占位接口，tasks 1.2）。
 *
 * 职责：BYOK 直连厂商（OpenAI 兼容 / Anthropic / Gemini），Key 加密存储，
 * 图片压缩去 EXIF，超时与错误映射；构影不运营任何中转服务端。
 * 落地任务：tasks 15.1–15.8（`design.md` 决策 7）。
 */
interface AiProvider
