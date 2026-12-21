package com.gouying.app.di

import com.gouying.app.ai.AiProvider
import com.gouying.app.data.GouyingDatabase
import com.gouying.app.data.SettingsStore
import com.gouying.app.vision.PerceptionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * 手动依赖注入容器（tasks 1.3；不使用 Hilt，也不提供全局可变的 Service Locator）。
 *
 * 由 [com.gouying.app.GouyingApplication] 在 `onCreate` 中创建唯一实例；界面与业务代码
 * 通过构造参数或 `Context.appContainer` 取用其中的只读单例。
 *
 * 骨架阶段（tasks 1）只有运行环境 [environment] 与 [appScope] 是真实实现；下面四个业务
 * 槽位暂时指向 [ScaffoldModules] 中的占位对象（无状态、无行为，见各对象 KDoc），
 * 等对应任务接入真实实现，只替换槽位右值，不改调用方：
 * - [settingsStore]    → tasks 4.2（DataStore）
 * - [database]         → tasks 4.1（Room）
 * - [perceptionEngine] → tasks 12.2（MediaPipe / TFLite）
 * - [aiProvider]       → tasks 15.1（BYOK 多模态适配）
 */
class AppContainer(
    val environment: AppEnvironment,
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) : AppGraph {

    override val appScope: CoroutineScope = scope

    /** DataStore 用户偏好（tasks 4.2 接入真实实现）。 */
    val settingsStore: SettingsStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { ScaffoldSettingsStore }

    /** Room 本地数据库（tasks 4.1 接入真实实现）。 */
    val database: GouyingDatabase by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { ScaffoldGouyingDatabase }

    /** 端侧视觉感知引擎（tasks 12.2 接入真实实现）。 */
    val perceptionEngine: PerceptionEngine by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { ScaffoldPerceptionEngine }

    /** 多模态大模型适配器（tasks 15.1 接入真实实现）。 */
    val aiProvider: AiProvider by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { ScaffoldAiProvider }
}
