package com.example.silvercareapp.data.network

import android.content.Context
import android.content.SharedPreferences

object NetworkConfigManager {
    private const val PREF_NAME = "NetworkConfig"
    private const val KEY_BASE_URL = "base_url"
    private const val DEFAULT_BASE_URL = "http://10.0.2.2:9090/api/"

    private lateinit var preferences: SharedPreferences

    fun init(context: Context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getBaseUrl(): String {
        return preferences.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
    }

    fun setBaseUrl(url: String) {
        preferences.edit().putString(KEY_BASE_URL, url).apply()
    }

    fun resetToDefault() {
        preferences.edit().putString(KEY_BASE_URL, DEFAULT_BASE_URL).apply()
    }
}