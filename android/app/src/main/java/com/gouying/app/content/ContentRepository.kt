package com.gouying.app.content

/**
 * 课程内容仓库契约（占位接口，tasks 1.2）。
 *
 * 职责：从 assets 加载 `curriculum.json` 与 `oneplus11.json` 并解析为领域模型；
 * 内容版本升级时只替换 assets 并按 `lessonId` 保留进度。
 * 落地任务：tasks 5.1–5.9（`design.md` 决策 11）。
 */
interface ContentRepository
