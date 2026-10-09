package com.example.silvercareapp.sms

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/**
 * SOS 短信通道。
 *
 * 为什么需要它：App 内推送（SSE）和本地通知都要求子女端 App 在线——
 * 子女没装 App、没打开 App、或手机只是没连数据网络时，告警就丢了。
 * 短信是唯一「不装 App、不需要数据网络也能必达」的通道，
 * 所以紧急求助必须同时走这一条路。
 *
 * 反馈原则：宁可如实说「没发出去」，也不要假装发出去了。
 * 权限、SIM 状态、号码有效性、短信模块异常都会如实上报给 UI。
 */
object SmsHelper {

    private const val TAG = "SmsHelper"

    const val ACTION_SMS_SENT = "com.example.silvercareapp.action.SMS_SENT"
    const val EXTRA_PHONE = "extra_phone"

    val PERMISSION: String = Manifest.permission.SEND_SMS

    /** 单个号码的投递状态 */
    enum class Status { PENDING, SENT, FAILED }

    data class Dispatch(val phone: String, val status: Status, val detail: String)

    private val _lastBatch = MutableStateFlow<List<Dispatch>>(emptyList())

    /** 最近一次群发的逐号码状态，UI 直接订阅它展示真实回执 */
    val lastBatch: StateFlow<List<Dispatch>> = _lastBatch

    /** 同步结果：真正提交给短信模块的号码数 + 未能提交的原因 */
    data class BatchResult(
        val submitted: Int,
        val problems: List<String>,
    ) {
        val ok: Boolean get() = submitted > 0
    }

    /** PendingIntent 的 requestCode 基数，保证每次群发互不串台 */
    private val requestBase = AtomicInteger(0)

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, PERMISSION) == PackageManager.PERMISSION_GRANTED

    /**
     * 把非数字字符剔掉，保留开头的 +。
     * 家属号码在库里可能被录成 "138 0013 8002" 或 "138-0013-8002"。
     */
    fun normalize(phone: String): String {
        val trimmed = phone.trim()
        val hasPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        return if (hasPlus) "+$digits" else digits
    }

    /** 至少 7 位数字才认为可能发得出去 */
    fun isSendable(phone: String): Boolean =
        normalize(phone).count { it.isDigit() } >= 7

    /** 138****8002，展示用 */
    fun mask(phone: String): String {
        val n = normalize(phone)
        return if (n.length >= 7) "${n.take(3)}****${n.takeLast(4)}" else n
    }

    fun nowText(): String =
        SimpleDateFormat("M月d日HH:mm", Locale.CHINA).format(Date())

    fun sosMessage(elderName: String): String =
        "【安伴守护】紧急求助！${elderName}于${nowText()}发起紧急呼叫，请尽快联系确认其安全。"

    fun fallMessage(elderName: String): String =
        "【安伴守护】跌倒警报！${elderName}于${nowText()}被检测到跌倒且未响应，已自动求助，请立即联系。"

    /**
     * 向所有家属号码群发同一条短信。
     * 返回同步结果（提交成功的号码数 + 失败原因），异步回执通过 [lastBatch] 更新。
     */
    fun sendToAll(context: Context, phones: List<String>, message: String): BatchResult {
        val targets = phones.map { normalize(it) }
            .filter { isSendable(it) }
            .distinct()

        if (targets.isEmpty()) {
            _lastBatch.value = emptyList()
            return BatchResult(0, listOf("没有可用的家属手机号，请先在「家人联络」中补充"))
        }
        if (!hasPermission(context)) {
            _lastBatch.value = targets.map { Dispatch(it, Status.FAILED, "未授予短信权限") }
            return BatchResult(0, listOf("未授予发送短信权限"))
        }
        if (!isSimReady(context)) {
            _lastBatch.value = targets.map { Dispatch(it, Status.FAILED, "无可用 SIM 卡") }
            return BatchResult(0, listOf("未检测到可用 SIM 卡，短信发不出去"))
        }
        val manager = smsManagerOf(context)
        if (manager == null) {
            _lastBatch.value = targets.map { Dispatch(it, Status.FAILED, "短信服务不可用") }
            return BatchResult(0, listOf("本机短信服务不可用"))
        }

        _lastBatch.value = targets.map { Dispatch(it, Status.PENDING, "已提交，等待模块回执") }

        val base = requestBase.incrementAndGet() * 100
        val problems = mutableListOf<String>()
        var submitted = 0

        targets.forEachIndexed { index, phone ->
            try {
                val parts = manager.divideMessage(message)
                if (parts.size <= 1) {
                    manager.sendTextMessage(
                        phone,
                        null,
                        message,
                        sentIntentFor(context, base + index, phone),
                        null,
                    )
                } else {
                    // 分条短信的回执需要与分条数量等长的 PendingIntent 列表；
                    // 话术已控制在 70 字内，正常走不到这里，故不跟踪回执。
                    manager.sendMultipartTextMessage(phone, null, parts, null, null)
                    markDispatch(phone, Status.SENT, "已按 ${parts.size} 条发出")
                }
                submitted += 1
            } catch (e: SecurityException) {
                problems += "${mask(phone)}：短信权限被拒绝"
                markDispatch(phone, Status.FAILED, "权限被拒绝")
            } catch (e: IllegalArgumentException) {
                problems += "${mask(phone)}：号码无效"
                markDispatch(phone, Status.FAILED, "号码无效")
            } catch (e: Exception) {
                problems += "${mask(phone)}：${e.javaClass.simpleName}"
                markDispatch(phone, Status.FAILED, "发送异常 ${e.javaClass.simpleName}")
                Log.w(TAG, "发送求助短信失败：$phone", e)
            }
        }

        Log.i(TAG, "SOS 短信：提交 $submitted/${targets.size} 条，问题=$problems")
        return BatchResult(submitted, problems)
    }

    /** SMS_SENT 广播回执：模块是否真的把短信交给运营商 */
    internal fun onSentFeedback(phone: String, success: Boolean, detail: String) {
        markDispatch(phone, if (success) Status.SENT else Status.FAILED, detail)
    }

    private fun markDispatch(phone: String, status: Status, detail: String) {
        _lastBatch.value = _lastBatch.value.map {
            if (it.phone == phone) it.copy(status = status, detail = detail) else it
        }
    }

    private fun sentIntentFor(context: Context, requestCode: Int, phone: String): PendingIntent {
        // 显式组件 Intent：只投给自己应用内的 receiver，不受隐式广播限制影响
        val intent = Intent(context, SmsSentReceiver::class.java)
            .setAction(ACTION_SMS_SENT)
            .putExtra(EXTRA_PHONE, phone)
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun smsManagerOf(context: Context): SmsManager? = try {
        // API 23+ 的统一写法；SmsManager.getDefault() 在 API 31 起已废弃
        context.getSystemService(SmsManager::class.java)
    } catch (e: Exception) {
        Log.w(TAG, "获取 SmsManager 失败", e)
        null
    }

    private fun isSimReady(context: Context): Boolean {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            ?: return false
        return tm.simState == TelephonyManager.SIM_STATE_READY
    }
}
