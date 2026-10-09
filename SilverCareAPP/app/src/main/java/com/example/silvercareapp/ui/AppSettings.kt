package com.example.silvercareapp.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 全局 UI 设置（适老化）。
 * - largeTextScale：字体缩放系数，1.0 = 标准，1.3 = 大字号模式。
 *   通过 CompositionLocalProvider(LocalDensity) 在 SilverCareApp 根部统一放大所有 sp 文本。
 * 使用 SharedPreferences 持久化，跨进程重启保留。
 */
object AppSettings {
    var largeTextScale by mutableStateOf(1.0f)
        private set

    private const val PREF_NAME = "silvercare_app_prefs"
    private const val KEY_LARGE_TEXT = "large_text"

    fun init(context: Context) {
        val on = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_LARGE_TEXT, false)
        largeTextScale = if (on) 1.3f else 1.0f
    }

    fun setLargeText(context: Context, on: Boolean) {
        largeTextScale = if (on) 1.3f else 1.0f
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_LARGE_TEXT, on).apply()
    }
}
