package com.gouying.app

import android.app.Application
import android.content.Context
import com.gouying.app.di.AndroidAppEnvironment
import com.gouying.app.di.AppContainer

/**
 * 构影 Application：在进程启动时构建唯一的 [AppContainer]（tasks 1.3）。
 */
class GouyingApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(AndroidAppEnvironment(this))
    }
}

/** 取得应用级 [AppContainer] 的便捷入口（仅应从本应用包内调用）。 */
val Context.appContainer: AppContainer
    get() = (applicationContext as GouyingApplication).container
