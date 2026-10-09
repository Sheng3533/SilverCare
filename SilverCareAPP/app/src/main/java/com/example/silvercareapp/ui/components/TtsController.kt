package com.example.silvercareapp.ui.components

import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * 对 Android 系统 TextToSpeech 的轻量封装，用于服药语音播报。
 * 完全使用设备本地 TTS 引擎，无任何第三方 API 费用。
 *
 * 用法：
 *   val tts = rememberTts()
 *   Button(onClick = { tts.speak("请服用阿莫西林，每次一片") }) { Text("播报") }
 */
class TtsState {
    private var tts: TextToSpeech? = null
    var isReady by mutableStateOf(false)
        private set

    fun attach(engine: TextToSpeech) {
        tts = engine
    }

    fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // 优先简体中文，缺失数据时用中文兜底
            val result = tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.CHINESE)
            }
            isReady = true
        }
    }

    /** 朗读文本；TTS 未就绪或文本为空时静默忽略 */
    fun speak(text: String) {
        if (!isReady || text.isBlank()) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_${System.nanoTime()}")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}

@Composable
fun rememberTts(): TtsState {
    val context = LocalContext.current
    val state = remember { TtsState() }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status -> state.onInit(status) }
        state.attach(engine)
        onDispose { state.shutdown() }
    }
    return state
}
