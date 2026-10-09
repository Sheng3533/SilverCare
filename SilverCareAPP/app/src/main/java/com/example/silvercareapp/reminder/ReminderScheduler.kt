package com.example.silvercareapp.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.silvercareapp.data.model.Medication
import java.util.Calendar

/**
 * 本地定时提醒：基于 AlarmManager.setRepeating 实现每日用药提醒与每日平安打卡提醒。
 * 不依赖任何第三方服务，零费用；通知渠道在首次启动时创建。
 */
object ReminderScheduler {

    private const val CHANNEL_ID = "silvercare_reminder"
    private const val CHANNEL_NAME = "用药与打卡提醒"
    private const val CHECKIN_ID = 900000L

    /** 创建通知渠道（Android 8+ 必须，否则通知不显示） */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(NotificationManager::class.java)
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH,
                )
                channel.description = "按时用药提醒与每日平安打卡提醒"
                mgr.createNotificationChannel(channel)
            }
        }
    }

    /** 展示一条通知（也可由广播接收器在闹钟触发时调用） */
    fun showNotification(context: Context, id: Long, title: String, content: String) {
        createChannel(context)
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()
        val mgr = context.getSystemService(NotificationManager::class.java)
        val notifyId = if (id.toInt() == 0) 1 else id.toInt()
        mgr.notify(notifyId, notification)
    }

    /** 为某条用药计划登记每日重复提醒（reminderTime 形如 08:00；未启用或时间无效则跳过） */
    fun scheduleMedication(context: Context, med: Medication) {
        val id = med.id ?: return
        val (hour, minute) = parseTime(med.reminderTime) ?: return
        if (med.isEnabled != true) return
        val pi = buildPendingIntent(context, id, "用药提醒", "该服用 ${med.name} 了")
        val am = context.getSystemService(AlarmManager::class.java)
        am.setRepeating(
            AlarmManager.RTC_WAKEUP,
            nextTriggerMillis(hour, minute),
            AlarmManager.INTERVAL_DAY,
            pi,
        )
    }

    fun cancelMedication(context: Context, id: Long) {
        val pi = buildPendingIntent(context, id, "", "")
        context.getSystemService(AlarmManager::class.java).cancel(pi)
    }

    /** 重新登记全部用药提醒：先取消再按当前列表重建（禁用项不会登记） */
    fun rescheduleAll(context: Context, meds: List<Medication>) {
        meds.forEach { cancelMedication(context, it.id ?: return@forEach) }
        meds.filter { it.isEnabled == true }.forEach { scheduleMedication(context, it) }
    }

    /** 每日 21:00 平安打卡提醒 */
    fun scheduleDailyCheckIn(context: Context) {
        val pi = buildPendingIntent(context, CHECKIN_ID, "每日平安打卡", "记得点一下「报平安」哦")
        val am = context.getSystemService(AlarmManager::class.java)
        am.setRepeating(
            AlarmManager.RTC_WAKEUP,
            nextTriggerMillis(21, 0),
            AlarmManager.INTERVAL_DAY,
            pi,
        )
    }

    private fun buildPendingIntent(
        context: Context,
        id: Long,
        title: String,
        content: String,
    ): PendingIntent {
        val requestCode = if (id.toInt() == 0) 1 else id.toInt()
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = "com.example.silvercareapp.REMINDER"
            putExtra("id", id)
            putExtra("title", title)
            putExtra("content", content)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /** 解析 "HH:mm" 为 (小时, 分钟)，非法返回 null（兼容 minSdk 24，不用 java.time） */
    private fun parseTime(s: String?): Pair<Int, Int>? {
        if (s.isNullOrBlank()) return null
        val parts = s.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h to m
    }

    private fun nextTriggerMillis(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_MONTH, 1)
        }
        return target.timeInMillis
    }
}
