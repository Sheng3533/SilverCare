package com.example.silvercareapp.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * 闹钟广播接收器：AlarmManager 到点触发后，读取 Intent 中携带的提醒内容并弹出通知。
 */
class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("id", 0L)
        val title = intent.getStringExtra("title") ?: "用药提醒"
        val content = intent.getStringExtra("content") ?: "该服药了"
        ReminderScheduler.showNotification(context, id, title, content)
    }
}
