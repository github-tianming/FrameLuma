package com.gouying.app.overlay

/**
 * 系统相机悬浮指导夹层契约（占位接口，tasks 1.2）。
 *
 * 职责：MediaProjection 屏幕分析 + 系统悬浮窗 + 前台服务的生命周期与会话控制；
 * 只读屏幕、不控制系统相机参数、不代按快门，屏幕帧只在内存处理、不落盘、不联网。
 * 落地任务：tasks 14.1–14.8（`design.md` 决策 6）。
 */
interface OverlayGuideController
