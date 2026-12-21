package com.gouying.app.vision

/**
 * 端侧视觉感知引擎契约（占位接口，tasks 1.2）。
 *
 * 职责：在 640px 缩略图上输出场景、主体 / 人脸、光照、主光方向、清晰度与稳定性；
 * 不依赖 Google Play 服务（MediaPipe Tasks Vision + TFLite 随 APK 打包）。
 * 落地任务：tasks 12.1–12.6（`design.md` 决策 2）。
 */
interface PerceptionEngine
