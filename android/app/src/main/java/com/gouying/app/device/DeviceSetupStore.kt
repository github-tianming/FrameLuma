package com.gouying.app.device

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * 首启设备识别与三问向导的结果（tasks 3.6）。
 *
 * 持久化到独立的 DataStore 文件 `device_setup.preferences_pb`（与 tasks 4.2 的通用偏好文件分开，
 * 避免同一文件出现多个 DataStore 实例）；向导可随时从「我的 → 重新运行设备自检」重跑并覆盖结果。
 */
enum class DeviceSetupSource { AUTO_DETECTED, WIZARD }

data class DeviceSetupRecord(
    /** 命中精编档案时的 profile id（oneplus11）或通用档案（generic）。 */
    val profileId: String,
    val brand: String?,
    val hasProMode: Boolean?,
    val hasTelephoto2x: Boolean?,
    val source: DeviceSetupSource,
    val completedAtEpochMs: Long,
) {
    companion object {
        /** 一加 11 命中精编档案：无需三问。 */
        fun curatedOnePlus11(nowMs: Long = System.currentTimeMillis()): DeviceSetupRecord = DeviceSetupRecord(
            profileId = DeviceProfile.ONEPLUS11_ID,
            brand = "一加",
            hasProMode = true,
            hasTelephoto2x = true,
            source = DeviceSetupSource.AUTO_DETECTED,
            completedAtEpochMs = nowMs,
        )

        /** 三问向导完成后的通用档案结果。 */
        fun fromWizard(answers: GenericDeviceAnswers, nowMs: Long = System.currentTimeMillis()): DeviceSetupRecord =
            DeviceSetupRecord(
                profileId = DeviceProfile.GENERIC_ID,
                brand = answers.brand,
                hasProMode = answers.hasProMode,
                hasTelephoto2x = answers.hasTelephoto2x,
                source = DeviceSetupSource.WIZARD,
                completedAtEpochMs = nowMs,
            )
    }
}

interface DeviceSetupStore {
    /** 当前首启结果；`null` 表示尚未完成识别 / 向导（首启闸门据此决定是否展示引导页）。 */
    val record: Flow<DeviceSetupRecord?>

    suspend fun read(): DeviceSetupRecord?

    suspend fun save(record: DeviceSetupRecord)

    suspend fun clear()
}

/** DataStore 实现（tasks 3.6）；[fileName] 仅测试需要隔离时改写。 */
class DataStoreDeviceSetupStore(
    context: Context,
    fileName: String = DEFAULT_FILE_NAME,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
) : DeviceSetupStore {

    private val appContext: Context = context.applicationContext

    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = { appContext.preferencesDataStoreFile(fileName) },
    )

    override val record: Flow<DeviceSetupRecord?> = dataStore.data.map { prefs -> prefs.toRecord() }

    override suspend fun read(): DeviceSetupRecord? = dataStore.data.first().toRecord()

    override suspend fun save(record: DeviceSetupRecord) {
        dataStore.edit { prefs ->
            prefs[KEY_COMPLETED] = true
            prefs[KEY_PROFILE_ID] = record.profileId
            if (record.brand != null) prefs[KEY_BRAND] = record.brand else prefs.remove(KEY_BRAND)
            if (record.hasProMode != null) prefs[KEY_HAS_PRO_MODE] = record.hasProMode else prefs.remove(KEY_HAS_PRO_MODE)
            if (record.hasTelephoto2x != null) {
                prefs[KEY_HAS_TELEPHOTO] = record.hasTelephoto2x
            } else {
                prefs.remove(KEY_HAS_TELEPHOTO)
            }
            prefs[KEY_SOURCE] = record.source.name
            prefs[KEY_COMPLETED_AT] = record.completedAtEpochMs
        }
    }

    override suspend fun clear() {
        dataStore.edit { prefs -> prefs.clear() }
    }

    private fun Preferences.toRecord(): DeviceSetupRecord? {
        if (this[KEY_COMPLETED] != true) return null
        val profileId = this[KEY_PROFILE_ID] ?: return null
        val source = this[KEY_SOURCE]
            ?.let { raw -> DeviceSetupSource.entries.firstOrNull { it.name == raw } }
            ?: DeviceSetupSource.WIZARD
        return DeviceSetupRecord(
            profileId = profileId,
            brand = this[KEY_BRAND],
            hasProMode = this[KEY_HAS_PRO_MODE],
            hasTelephoto2x = this[KEY_HAS_TELEPHOTO],
            source = source,
            completedAtEpochMs = this[KEY_COMPLETED_AT] ?: 0L,
        )
    }

    companion object {
        /** 独立于通用设置的 DataStore 文件名（不含 `.preferences_pb` 后缀）。 */
        const val DEFAULT_FILE_NAME: String = "device_setup"

        private val KEY_COMPLETED = booleanPreferencesKey("completed")
        private val KEY_PROFILE_ID = stringPreferencesKey("profile_id")
        private val KEY_BRAND = stringPreferencesKey("brand")
        private val KEY_HAS_PRO_MODE = booleanPreferencesKey("has_pro_mode")
        private val KEY_HAS_TELEPHOTO = booleanPreferencesKey("has_telephoto_2x")
        private val KEY_SOURCE = stringPreferencesKey("source")
        private val KEY_COMPLETED_AT = longPreferencesKey("completed_at_ms")
    }
}

/** 内存实现：JVM 单测 / 无 Android 上下文环境使用。 */
class InMemoryDeviceSetupStore(initial: DeviceSetupRecord? = null) : DeviceSetupStore {
    private val state = MutableStateFlow(initial)

    override val record: Flow<DeviceSetupRecord?> = state

    override suspend fun read(): DeviceSetupRecord? = state.value

    override suspend fun save(record: DeviceSetupRecord) {
        state.value = record
    }

    override suspend fun clear() {
        state.value = null
    }
}
