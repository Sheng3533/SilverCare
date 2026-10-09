package com.example.silvercareapp.data.network

import android.content.Context
import android.content.SharedPreferences

object SessionManager {
    private const val PREF_NAME = "UserSession"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_PHONE = "phone"
    private const val KEY_NAME = "name"
    private const val KEY_ROLE = "role"
    private const val KEY_EXPIRE_TIME = "expire_time"
    private const val SESSION_DURATION_MILLIS = 30L * 24L * 60L * 60L * 1000L

    private lateinit var preferences: SharedPreferences

    fun init(context: Context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveSession(userId: Long, phone: String, name: String, role: String) {
        val expireTime = System.currentTimeMillis() + SESSION_DURATION_MILLIS
        preferences.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_PHONE, phone)
            .putString(KEY_NAME, name)
            .putString(KEY_ROLE, role)
            .putLong(KEY_EXPIRE_TIME, expireTime)
            .apply()
    }

    fun isSessionValid(): Boolean {
        val expireTime = preferences.getLong(KEY_EXPIRE_TIME, 0)
        return expireTime > System.currentTimeMillis()
    }

    fun getUserId(): Long? {
        return if (isSessionValid()) preferences.getLong(KEY_USER_ID, -1).takeIf { it != -1L } else null
    }

    fun getPhone(): String? {
        return if (isSessionValid()) preferences.getString(KEY_PHONE, null) else null
    }

    fun getName(): String? {
        return if (isSessionValid()) preferences.getString(KEY_NAME, null) else null
    }

    fun getRole(): String? {
        return if (isSessionValid()) preferences.getString(KEY_ROLE, null) else null
    }

    fun clearSession() {
        preferences.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_PHONE)
            .remove(KEY_NAME)
            .remove(KEY_ROLE)
            .remove(KEY_EXPIRE_TIME)
            .apply()
    }
}