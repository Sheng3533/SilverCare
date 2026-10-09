package com.example.silvercareapp.data.remote

import android.util.Log
import com.example.silvercareapp.data.model.Alert
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * 轻量 SSE 客户端：订阅后端 /api/alerts/stream?userId=，实时接收告警推送。
 * 基于 HttpURLConnection + 手动解析 text/event-stream，零新增依赖（不引 WebSocket）。
 *
 * 事件：
 *  - alert        : 新生成的告警（后端在 createAlertsForElder 时推送老人本人与每位家属各自那条）
 *  - alert-update : 告警状态变更（已读/已处理），后端 markAsRead/markAsHandled 时推送
 *
 * 说明：EventSource 无法自定义请求头，故用 query 参数传 userId（与 X-User-Id 同源）。
 */
object SseManager {

    private const val TAG = "SseManager"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _events = MutableSharedFlow<SseAlertEvent>(extraBufferCapacity = 64)
    val events = _events.asSharedFlow()

    @Volatile private var connection: HttpURLConnection? = null
    @Volatile private var running = false

    fun connect(baseUrl: String, userId: Long) {
        if (running) return
        running = true
        scope.launch {
            while (running) {
                var normalEnd = false
                try {
                    normalEnd = openAndRead(baseUrl, userId)
                } catch (e: Exception) {
                    Log.w(TAG, "SSE 连接异常: ${e.message}")
                } finally {
                    connection = null
                }
                if (!running) break
                if (!normalEnd) delay(3000) // 连接失败或被关闭，3 秒后重连
            }
            running = false
        }
    }

    /** @return true 表示被主动断开；false 表示异常需重连 */
    private fun openAndRead(baseUrl: String, userId: Long): Boolean {
        val url = URL("${baseUrl}alerts/stream?userId=$userId")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "text/event-stream")
            connectTimeout = 15000
            readTimeout = 0 // 长连接，不设读超时
        }
        connection = conn
        val reader = BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8))
        var eventName: String? = null
        val data = StringBuilder()
        while (running) {
            val line = reader.readLine() ?: break
            when {
                line.startsWith("event:") -> eventName = line.substring(6).trim()
                line.startsWith("data:") -> data.append(line.substring(5).trim())
                line.isEmpty() -> {
                    if (eventName != null && data.isNotEmpty()) {
                        emit(eventName!!, data.toString())
                        eventName = null
                        data.clear()
                    }
                }
            }
        }
        return true
    }

    fun disconnect() {
        running = false
        try { connection?.disconnect() } catch (_: Exception) { }
        connection = null
    }

    private fun emit(event: String, raw: String) {
        try {
            val alert = JSONObject(raw).toAlert()
            _events.tryEmit(SseAlertEvent(event, alert))
        } catch (e: Exception) {
            Log.w(TAG, "SSE 数据解析失败: ${e.message}")
        }
    }
}

data class SseAlertEvent(val type: String, val alert: Alert)

/**
 * 兼容后端 Jackson 的两种布尔序列化写法：
 * isRead/read、isHandled/handled，避免字段名不一致导致状态不同步。
 */
private fun JSONObject.toAlert(): Alert {
    val id = optLong("id", 0L)
    val elderUserId = optLong("elderUserId", 0L)
    val childUserId = if (isNull("childUserId")) null else optLong("childUserId")
    val alertType = optString("alertType", "")
    val title = optString("title", "")
    val content = if (isNull("content")) null else optString("content")
    val isRead = optBoolean("isRead", false) || optBoolean("read", false)
    val isHandled = optBoolean("isHandled", false) || optBoolean("handled", false)
    val createdAt = optString("createdAt", "")
    return Alert(id, elderUserId, childUserId, alertType, title, content, isRead, isHandled, createdAt)
}
