package com.gouying.app.di

import com.gouying.app.ai.AiProvider
import com.gouying.app.data.GouyingDatabase
import com.gouying.app.data.SettingsStore
import com.gouying.app.vision.PerceptionEngine

/**
 * 骨架阶段的占位模块（tasks 1.3）。
 *
 * ⚠️ 仅用于让 [AppContainer] 在业务模块落地之前即可构造并完成装配检查：
 * 它们不持有状态、不执行行为，**不是**真实实现，业务代码不应直接引用。
 * 真实实现由以下任务接入，并替换 [AppContainer] 中对应槽位的右值：
 * - [GouyingDatabase]  → tasks 4.1（Room）
 * - [SettingsStore]    → tasks 4.2（DataStore）
 * - [PerceptionEngine] → tasks 12.2（MediaPipe / TFLite）
 * - [AiProvider]       → tasks 15.1（BYOK 多模态适配）
 */
internal object ScaffoldGouyingDatabase : GouyingDatabase

internal object ScaffoldSettingsStore : SettingsStore

internal object ScaffoldPerceptionEngine : PerceptionEngine

internal object ScaffoldAiProvider : AiProvider
