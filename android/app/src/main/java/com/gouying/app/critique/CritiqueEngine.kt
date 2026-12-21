package com.gouying.app.critique

/**
 * 点评引擎契约（占位接口，tasks 1.2）。
 *
 * 职责：端侧基础评分（离线、只测可测量指标）与云端多模态点评的编排、结果合并、进步曲线。
 * 约定：未配 Key / 失败时回退端侧评分并如实标注来源，不伪装。
 * 落地任务：tasks 16.1–16.8（`design.md` 决策 8）。
 */
interface CritiqueEngine
