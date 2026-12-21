package com.gouying.app.camera

/**
 * 相机帧源契约（占位接口，tasks 1.2）。
 *
 * 职责：CameraX 绑定、Camera2 Interop、手动拍摄控制、镜头切换（0.6x / 1x / 2x 映射真实物理镜头）。
 * 落地任务：tasks 13.1–13.2（`design.md` 决策 1 / 5）。
 */
interface FrameSource
