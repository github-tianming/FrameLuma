package com.gouying.app.coach

/**
 * 实时指导契约（占位接口，tasks 1.2）。
 *
 * 职责：提示规则、提示仲裁（帧门控 / 迟滞 / 冷却 / 优先级抢占）、可拍准备度 0–100、跟着练。
 * 约定：同一时刻只输出一条主提示；不自动按快门。
 * 落地任务：tasks 13.3–13.8（`design.md` 决策 5）。
 */
interface CoachEngine
