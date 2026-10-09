package com.example.silvercareapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.silvercareapp.data.model.CheckInStatus
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateSuccess

/**
 * 每日平安打卡卡片（老人端首页）。
 * 未打卡时展示醒目的「一键报平安」按钮；已打卡则展示打卡时间与连续天数。
 */
@Composable
fun CheckInCard(
    status: CheckInStatus?,
    isSubmitting: Boolean,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val checkedIn = status?.checkedInToday == true
    val accent = if (checkedIn) StateSuccess else MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularIconBox(
                    icon = if (checkedIn) Icons.Filled.CheckCircle else Icons.Filled.Favorite,
                    tint = accent,
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (checkedIn) "今日已报平安" else "今日还没报平安",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (checkedIn) {
                            checkInSubtitle(status)
                        } else {
                            "点一下「报平安」，子女那边就能看到您今天一切安好"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (!checkedIn) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSubmitting) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isSubmitting) { onCheckIn() },
                ) {
                    Text(
                        text = if (isSubmitting) "提交中…" else "一键报平安",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                    )
                }
            }
        }
    }
}

/**
 * 家属关怀留言卡片（老人端首页）：大字展示家人最近一条留言，并支持 TTS 语音朗读。
 */
@Composable
fun FamilyCareCard(
    senderName: String?,
    content: String,
    isRead: Boolean,
    onSpeak: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CircularIconBox(
                    icon = Icons.Filled.Favorite,
                    tint = StateError,
                    size = 32.dp,
                    iconSize = 18.dp,
                )
                Text(
                    text = "家人关怀",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.weight(1f))
                if (!isRead) {
                    Surface(
                        color = StateError,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = "新",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = senderName?.let { "—— $it" } ?: "—— 家人",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onSpeak() },
                ) {
                    Text(
                        text = "🔊 读给我听",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { onOpen() },
                ) {
                    Text(
                        text = "全部留言",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

/** 已打卡副标题：「打卡时间 12:30 · 已连续 5 天」 */
private fun checkInSubtitle(status: CheckInStatus?): String {
    val time = formatClockTime(status?.checkInAt)
    val streak = status?.streakDays ?: 0
    val parts = mutableListOf<String>()
    if (time != null) parts.add("打卡时间 $time")
    if (streak > 0) parts.add("已连续 $streak 天")
    return if (parts.isEmpty()) "家人都看到了，安心" else parts.joinToString(" · ")
}

/** 从 ISO 时间串里取出 HH:mm（如 2026-09-11T12:30:45 → 12:30） */
private fun formatClockTime(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val t = raw.indexOf('T')
    if (t >= 0 && raw.length >= t + 6) {
        return raw.substring(t + 1, t + 6)
    }
    return raw
}
