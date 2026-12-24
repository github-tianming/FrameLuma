package com.gouying.app.di

import android.content.Context
import android.content.pm.ApplicationInfo
import java.io.File

/** [AppEnvironment] 的 Android 实现（由 [com.gouying.app.GouyingApplication] 创建）。 */
class AndroidAppEnvironment(private val context: Context) : AppEnvironment {

    override val appId: String
        get() = context.packageName

    override val filesDir: File
        get() = context.filesDir

    override val isDebug: Boolean
        get() = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    override val androidContext: Context
        get() = context.applicationContext ?: context
}
