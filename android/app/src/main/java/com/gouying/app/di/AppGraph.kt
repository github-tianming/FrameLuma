package com.gouying.app.di

import kotlinx.coroutines.CoroutineScope

/**
 * 应用级依赖图的只读视图（骨架阶段的占位契约，tasks 1.2）。
 *
 * [AppContainer] 是它唯一的实现；后续任务按需在此扩展只读依赖槽位。
 */
interface AppGraph {
    /** 与进程同生命周期的应用级协程作用域。 */
    val appScope: CoroutineScope
}
