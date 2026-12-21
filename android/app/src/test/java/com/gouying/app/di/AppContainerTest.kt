package com.gouying.app.di

import java.io.File
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * AppContainer 装配测试（tasks 1.3）。
 * 注意：当前四个业务槽位是 ScaffoldModules 占位对象（见 AppContainer KDoc），
 * 本测试只证明容器可构造、槽位可解析且为单例；真实实现接入后应补充行为测试。
 */
class AppContainerTest {

    private val environment = object : AppEnvironment {
        override val appId: String = "com.gouying.app"
        override val filesDir: File = File("build/tmp/gouying-container-test")
        override val isDebug: Boolean = true
    }

    @Test
    fun containerConstructsAllDependencySlots() {
        val container = AppContainer(environment)

        assertNotNull(container.appScope)
        assertNotNull(container.settingsStore)
        assertNotNull(container.database)
        assertNotNull(container.perceptionEngine)
        assertNotNull(container.aiProvider)
    }

    @Test
    fun dependencySlotsAreSingletonsWithinContainer() {
        val container = AppContainer(environment)

        assertSame(container.appScope, container.appScope)
        assertSame(container.settingsStore, container.settingsStore)
        assertSame(container.database, container.database)
        assertSame(container.perceptionEngine, container.perceptionEngine)
        assertSame(container.aiProvider, container.aiProvider)
    }

    @Test
    fun separateContainersExposeTheirOwnScope() {
        val first = AppContainer(environment)
        val second = AppContainer(environment)

        assertNotSame(first.appScope, second.appScope)
    }
}
