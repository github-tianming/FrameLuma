package com.gouying.app.di

import java.io.File

/**
 * 应用运行环境抽象：让 [AppContainer] 不直接依赖 Android Framework，可在 JVM 单元测试中构造。
 */
interface AppEnvironment {
    val appId: String
    val filesDir: File
    val isDebug: Boolean
}
