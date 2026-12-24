package com.gouying.app.di

import android.content.Context
import java.io.File

/**
 * 应用运行环境抽象：让 [AppContainer] 不直接依赖 Android Framework，可在 JVM 单元测试中构造。
 */
interface AppEnvironment {
    val appId: String
    val filesDir: File
    val isDebug: Boolean

    /**
     * Android 平台上下文（由 [AndroidAppEnvironment] 提供）。
     * 纯 JVM 单元测试环境返回 null：依赖平台上下文的槽位（设备档案 assets、DataStore、相机探测）
     * 回退为无害的内存 / 不可用实现，保证容器仍可构造。
     */
    val androidContext: Context? get() = null
}
