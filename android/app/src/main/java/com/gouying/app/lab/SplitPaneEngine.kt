package com.gouying.app.lab

/**
 * 三分屏变量实验引擎契约（占位接口，tasks 1.2）。
 *
 * 职责：同一帧源生成「基准 / 调低 / 调高」三格，只改一个变量；
 * 双实现：同帧模拟（SIM，默认）与实时实拍（LIVE，三连拍或切物理镜头），每格必须如实标注来源。
 * 落地任务：tasks 7.1–7.8（`design.md` 决策 4）。
 */
interface SplitPaneEngine
