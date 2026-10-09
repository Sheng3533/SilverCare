package com.example.silvercareapp.ui.components

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.util.Locale

/**
 * 老人端语音助手拨号的底层封装。
 *
 * 使用 Android 系统自带的语音识别（RecognizerIntent.ACTION_RECOGNIZE_SPEECH）：
 * 识别由系统语音服务完成，**免费、不需要 RECORD_AUDIO 权限**，也不依赖任何第三方 SDK。
 * 老人只需说「给儿子打电话」，App 匹配到家人后调起拨号盘（ACTION_DIAL）。
 */
@Composable
fun rememberVoiceRecognizer(
    onResult: (String) -> Unit,
    onUnavailable: () -> Unit = {},
    prompt: String = "请说：给儿子打电话",
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val text = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!text.isNullOrBlank()) {
                onResult(text)
            }
        }
    }

    return remember(launcher, prompt) {
        {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.SIMPLIFIED_CHINESE.toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            }
            try {
                launcher.launch(intent)
            } catch (e: Exception) {
                // 设备未安装系统语音识别服务时不要崩溃，交给调用方提示
                onUnavailable()
            }
        }
    }
}

/**
 * 从识别文本里匹配联系人电话。
 *
 * @param candidates (可匹配的称呼, 电话号码) 列表，例如 ("儿子", childPhone)、("小明", childPhone)。
 *                   长称呼优先，避免「女儿」被更短的词抢先误匹配。
 */
fun matchContactPhone(text: String, candidates: List<Pair<String, String>>): String? {
    if (text.isBlank()) return null
    return candidates
        .filter { (label, phone) ->
            label.isNotBlank() && phone.isNotBlank() && text.contains(label)
        }
        .maxByOrNull { (label, _) -> label.length }
        ?.second
}

/** 只调起拨号盘，不直接拨出（无需 CALL_PHONE 权限，老人可再确认一次） */
fun buildDialIntent(phone: String): Intent =
    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.trim()}"))
