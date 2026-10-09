package com.example.silvercareapp.sms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager

/**
 * 接收短信模块的 SMS_SENT 回执，交给 [SmsHelper] 更新逐号码状态。
 *
 * 它只负责「如实反馈」：把模块返回的结果码翻译成人话，UI 才能区分
 * 「真的交给运营商了」和「提交了但模块拒收」。
 */
class SmsSentReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != SmsHelper.ACTION_SMS_SENT) return

        val phone = intent.getStringExtra(SmsHelper.EXTRA_PHONE).orEmpty()
        val code = resultCode
        SmsHelper.onSentFeedback(phone, code == Activity.RESULT_OK, describe(code))
    }

    private fun describe(code: Int): String = when (code) {
        Activity.RESULT_OK -> "已交给运营商"
        SmsManager.RESULT_ERROR_GENERIC_FAILURE -> "失败：卡被拒/欠费"
        SmsManager.RESULT_ERROR_NO_SERVICE -> "失败：当前无信号"
        SmsManager.RESULT_ERROR_NULL_PDU -> "失败：短信报文异常"
        SmsManager.RESULT_ERROR_RADIO_OFF -> "失败：飞行模式或无线电关闭"
        SmsManager.RESULT_ERROR_LIMIT_EXCEEDED -> "失败：超出发送频次上限"
        SmsManager.RESULT_ERROR_SHORT_CODE_NOT_ALLOWED -> "失败：不允许发短号"
        SmsManager.RESULT_ERROR_SHORT_CODE_NEVER_ALLOWED -> "失败：被运营商禁用短号"
        else -> "失败：模块错误码 $code"
    }
}
