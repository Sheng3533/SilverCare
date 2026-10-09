package com.example.silvercareapp.data.preferences

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "silvercare_prefs")

/**
 * 统一的本地偏好存储。
 * - 用药"已服"状态按日期持久化（重启后不丢失）。
 * - 各设置开关持久化（消息提醒、设备功能开关）。
 */
object AppPreferences {

    // ---------- 用药已服状态（按日期） ----------

    private fun takenKey(date: String) = stringSetPreferencesKey("taken_$date")

    fun takenFlow(context: Context, date: String): Flow<Set<String>> =
        context.dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { it[takenKey(date)] ?: emptySet() }

    suspend fun setTaken(context: Context, date: String, id: String, taken: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[takenKey(date)] ?: emptySet()
            prefs[takenKey(date)] = if (taken) current + id else current - id
        }
    }

    // ---------- 设置开关 ----------

    private fun settingKey(name: String) = booleanPreferencesKey("setting_$name")

    fun settingFlow(context: Context, name: String, default: Boolean): Flow<Boolean> =
        context.dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { it[settingKey(name)] ?: default }

    suspend fun setSetting(context: Context, name: String, value: Boolean) {
        context.dataStore.edit { it[settingKey(name)] = value }
    }
}

/**
 * 在 Composable 中读取并写入一个布尔设置。
 * 返回当前值与切换回调，用法：
 *   val (value, setValue) = rememberSetting("msg_heart_rate", true)
 */
@Composable
fun rememberSetting(name: String, default: Boolean = true): Pair<Boolean, (Boolean) -> Unit> {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val value by AppPreferences.settingFlow(context, name, default)
        .collectAsStateWithLifecycle(default)
    val setValue: (Boolean) -> Unit = remember {
        { v: Boolean -> scope.launch { AppPreferences.setSetting(context, name, v) } }
    }
    return value to setValue
}
