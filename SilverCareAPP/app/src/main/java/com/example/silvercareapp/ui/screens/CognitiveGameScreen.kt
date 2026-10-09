package com.example.silvercareapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.silvercareapp.data.model.CognitiveSummary
import com.example.silvercareapp.ui.components.BackTopBar
import com.example.silvercareapp.ui.components.CircularIconBox
import com.example.silvercareapp.ui.theme.Primary
import com.example.silvercareapp.ui.theme.PrimaryLight
import com.example.silvercareapp.ui.theme.StateError
import com.example.silvercareapp.ui.theme.StateInfo
import com.example.silvercareapp.ui.theme.StateSuccess
import com.example.silvercareapp.ui.theme.StateWarning
import com.example.silvercareapp.viewmodel.CognitiveViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/** 游戏类型常量（与后端 CognitiveRecordService.GAME_TYPES 对齐） */
private const val GAME_MEMORY = "MEMORY"
private const val GAME_ARITHMETIC = "ARITHMETIC"
private const val GAME_DIGIT = "DIGIT"

/**
 * 认知小游戏（9 大核心功能之一）——纯本地玩法，零成本、离线可玩；
 * 每局结束把成绩上报后端（失败也不影响继续玩），供本页概览与子女端了解训练参与度。
 */
@Composable
fun CognitiveGameScreen(
    onBack: () -> Unit,
    viewModel: CognitiveViewModel,
    elderId: Long? = null,
    modifier: Modifier = Modifier,
) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val syncFailed by viewModel.syncFailed.collectAsStateWithLifecycle()

    var selectedGame by remember { mutableStateOf(GAME_MEMORY) }
    var syncHint by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(elderId) { viewModel.load(elderId) }
    LaunchedEffect(syncFailed) {
        if (syncFailed) {
            syncHint = "本局成绩暂未同步（请检查网络或后端是否已重启）"
        }
    }
    LaunchedEffect(errorMessage) {
        if (syncHint == null && errorMessage != null) syncHint = errorMessage
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        BackTopBar(title = "认知小游戏", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SummaryCard(summary = summary)

            if (syncHint != null) {
                Text(
                    text = syncHint ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = StateWarning,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            GameTabs(
                selected = selectedGame,
                onSelect = { selectedGame = it },
            )

            when (selectedGame) {
                GAME_MEMORY -> MemoryGame(
                    onFinish = { score, max, seconds ->
                        viewModel.submitResult(elderId, GAME_MEMORY, score, max, seconds)
                    },
                )
                GAME_ARITHMETIC -> ArithmeticGame(
                    onFinish = { score, max, seconds ->
                        viewModel.submitResult(elderId, GAME_ARITHMETIC, score, max, seconds)
                    },
                )
                else -> DigitGame(
                    onFinish = { score, max, seconds ->
                        viewModel.submitResult(elderId, GAME_DIGIT, score, max, seconds)
                    },
                )
            }

            if (records.isNotEmpty()) {
                RecentRecordCard(records.take(5))
            }

            Text(
                text = "小提示：每天玩 5 分钟，动脑又开心。温馨提示不是医疗诊断，如有记忆明显下降请咨询医生。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
    }
}

// ==================== 概览 ====================

@Composable
private fun SummaryCard(summary: CognitiveSummary) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PrimaryLight,
        border = androidx.compose.foundation.BorderStroke(1.dp, Primary.copy(alpha = 0.25f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularIconBox(
                    icon = Icons.Filled.Psychology,
                    tint = Primary,
                    size = 44.dp,
                    iconSize = 24.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "动脑小天地",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "累计训练 ${summary.totalSessions} 局 · 今日 ${summary.todaySessions} 局",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                summary.games.forEach { game ->
                    val meta = gameMeta(game.gameType)
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(text = meta.second, fontSize = 20.sp)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (game.bestScore == null) "--"
                                else "${game.bestScore}/${game.maxScore ?: 0}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Primary,
                            )
                            Text(
                                text = meta.first,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun gameMeta(gameType: String): Pair<String, String> = when (gameType) {
    GAME_MEMORY -> "记忆配对" to "🃏"
    GAME_ARITHMETIC -> "算数达人" to "🔢"
    GAME_DIGIT -> "数字记忆" to "🧠"
    else -> gameType to "🎯"
}

@Composable
private fun GameTabs(selected: String, onSelect: (String) -> Unit) {
    val tabs = listOf(
        Triple(GAME_MEMORY, "🃏 记忆配对", "翻牌找相同"),
        Triple(GAME_ARITHMETIC, "🔢 算数达人", "算一算"),
        Triple(GAME_DIGIT, "🧠 数字记忆", "记数字"),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        tabs.forEach { (type, label, hint) ->
            val active = selected == type
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(type) },
                shape = RoundedCornerShape(16.dp),
                color = if (active) Primary else MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (active) Primary else MaterialTheme.colorScheme.outline,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color.White.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

// ==================== 游戏一：记忆配对 ====================

private data class FlipCard(val id: Int, val emoji: String, val matched: Boolean = false, val revealed: Boolean = false)

private val MEMORY_EMOJIS = listOf("🍎", "🌻", "🐦", "🏠", "☂️", "🚗")

private fun newMemoryDeck(): List<FlipCard> =
    (MEMORY_EMOJIS + MEMORY_EMOJIS).shuffled().mapIndexed { index, emoji ->
        FlipCard(id = index, emoji = emoji)
    }

@Composable
private fun MemoryGame(onFinish: (Int, Int, Int) -> Unit) {
    val scope = rememberCoroutineScope()
    var roundKey by remember { mutableStateOf(0) }
    var cards by remember { mutableStateOf(newMemoryDeck()) }
    var firstPick by remember { mutableStateOf<Int?>(null) }
    var locked by remember { mutableStateOf(false) }
    var matchedPairs by remember { mutableStateOf(0) }
    var seconds by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val maxPairs = MEMORY_EMOJIS.size

    LaunchedEffect(roundKey) {
        cards = newMemoryDeck()
        firstPick = null
        locked = false
        matchedPairs = 0
        seconds = 0
        finished = false
    }

    LaunchedEffect(roundKey, finished) {
        while (!finished) {
            delay(1000)
            if (!finished) seconds += 1
        }
    }

    // 一局结束即上报成绩（离线时只提示未同步，不影响继续玩）
    LaunchedEffect(finished) {
        if (finished) onFinish(matchedPairs, maxPairs, seconds)
    }

    if (finished) {
        RoundFinishedDialog(
            title = "记忆配对完成",
            score = matchedPairs,
            maxScore = maxPairs,
            seconds = seconds,
            onPlayAgain = { roundKey += 1 },
        )
    }

    GameCard(
        title = "记忆配对",
        hint = "翻开两张卡片，找出相同的图案",
        status = "已配对 $matchedPairs / $maxPairs 对 · 用时 ${seconds} 秒",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            cards.chunked(3).forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowCards.forEach { card ->
                        MemoryCardView(
                            card = card,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            onClick = {
                                if (locked || card.matched || card.revealed) return@MemoryCardView
                                val current = cards.toMutableList()
                                current[card.id] = card.copy(revealed = true)
                                val first = firstPick
                                if (first == null) {
                                    firstPick = card.id
                                    cards = current
                                } else {
                                    locked = true
                                    cards = current
                                    val firstCard = current.first { it.id == first }
                                    if (firstCard.emoji == card.emoji) {
                                        cards = current.map {
                                            if (it.id == first || it.id == card.id) it.copy(matched = true, revealed = true)
                                            else it
                                        }
                                        matchedPairs += 1
                                        firstPick = null
                                        locked = false
                                        if (matchedPairs >= maxPairs) finished = true
                                    } else {
                                        scope.launch {
                                            delay(900)
                                            cards = cards.map {
                                                if (it.id == first || it.id == card.id) it.copy(revealed = false) else it
                                            }
                                            firstPick = null
                                            locked = false
                                        }
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryCardView(card: FlipCard, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val faceUp = card.revealed || card.matched
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = when {
            card.matched -> StateSuccess.copy(alpha = 0.15f)
            faceUp -> MaterialTheme.colorScheme.surface
            else -> Primary.copy(alpha = 0.12f)
        },
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (card.matched) StateSuccess else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = if (faceUp) card.emoji else "?",
                fontSize = if (faceUp) 30.sp else 24.sp,
                fontWeight = FontWeight.Bold,
                color = if (faceUp) MaterialTheme.colorScheme.onSurface else Primary,
            )
        }
    }
}

// ==================== 游戏二：算数达人 ====================

private data class ArithmeticQuestion(val text: String, val answer: Int, val options: List<Int>)

private fun newArithmeticQuestions(count: Int = 8): List<ArithmeticQuestion> {
    val list = mutableListOf<ArithmeticQuestion>()
    var guard = 0
    while (list.size < count && guard < count * 30) {
        guard++
        val isAdd = Random.nextBoolean()
        val text: String
        val answer: Int
        if (isAdd) {
            val a = Random.nextInt(10, 60)
            val b = Random.nextInt(5, 40)
            if (a + b > 100) continue
            answer = a + b
            text = "$a + $b = ?"
        } else {
            val a = Random.nextInt(30, 99)
            val b = Random.nextInt(5, a)
            answer = a - b
            text = "$a - $b = ?"
        }
        val options = mutableSetOf(answer)
        var inner = 0
        while (options.size < 4 && inner < 40) {
            inner++
            val delta = Random.nextInt(1, 11) * (if (Random.nextBoolean()) 1 else -1)
            val candidate = answer + delta
            if (candidate >= 0 && candidate <= 130) options.add(candidate)
        }
        var extra = answer + 1
        while (options.size < 4 && extra <= answer + 80) {
            if (!options.contains(extra)) options.add(extra)
            extra++
        }
        list.add(ArithmeticQuestion(text, answer, options.toList().shuffled()))
    }
    return list
}

@Composable
private fun ArithmeticGame(onFinish: (Int, Int, Int) -> Unit) {
    val scope = rememberCoroutineScope()
    var roundKey by remember { mutableStateOf(0) }
    var questions by remember { mutableStateOf(newArithmeticQuestions()) }
    var index by remember { mutableStateOf(0) }
    var correct by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var seconds by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val total = if (questions.isEmpty()) 8 else questions.size

    LaunchedEffect(roundKey) {
        questions = newArithmeticQuestions()
        index = 0
        correct = 0
        picked = null
        seconds = 0
        finished = false
    }

    LaunchedEffect(roundKey, finished) {
        while (!finished) {
            delay(1000)
            if (!finished) seconds += 1
        }
    }

    LaunchedEffect(finished) {
        if (finished) onFinish(correct, total, seconds)
    }

    if (finished) {
        RoundFinishedDialog(
            title = "算数达人完成",
            score = correct,
            maxScore = total,
            seconds = seconds,
            onPlayAgain = { roundKey += 1 },
        )
    }

    val question = questions.getOrNull(index)

    GameCard(
        title = "算数达人",
        hint = "选一选，看看算得对不对",
        status = "第 ${minOf(index + 1, total)} / $total 题 · 已答对 $correct 题",
    ) {
        if (question == null) {
            Text(text = "题目准备中…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = question.text,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                question.options.chunked(2).forEach { rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowOptions.forEach { option ->
                            val isCorrect = option == question.answer
                            val bg = when {
                                picked == null -> MaterialTheme.colorScheme.surface
                                isCorrect -> StateSuccess.copy(alpha = 0.18f)
                                picked == option -> StateError.copy(alpha = 0.18f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val fg = when {
                                picked == null -> MaterialTheme.colorScheme.onSurface
                                isCorrect -> StateSuccess
                                picked == option -> StateError
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (picked != null) return@clickable
                                        picked = option
                                        if (isCorrect) correct += 1
                                        scope.launch {
                                            delay(700)
                                            if (index + 1 >= total) {
                                                finished = true
                                            } else {
                                                index += 1
                                                picked = null
                                            }
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = bg,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = option.toString(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = fg,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== 游戏三：数字记忆 ====================

private const val DIGIT_START_LEVEL = 3
private const val DIGIT_MAX_LEVEL = 8

private fun newDigitSequence(length: Int): String =
    (1..length).joinToString("") { position ->
        if (position == 1) Random.nextInt(1, 10).toString() else Random.nextInt(0, 10).toString()
    }

@Composable
private fun DigitGame(onFinish: (Int, Int, Int) -> Unit) {
    var roundKey by remember { mutableStateOf(0) }
    var level by remember { mutableStateOf(DIGIT_START_LEVEL) }
    var sequence by remember { mutableStateOf(newDigitSequence(DIGIT_START_LEVEL)) }
    var showing by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf("") }
    var bestLevel by remember { mutableStateOf(0) }
    var seconds by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var wrong by remember { mutableStateOf(false) }

    LaunchedEffect(roundKey) {
        level = DIGIT_START_LEVEL
        sequence = newDigitSequence(DIGIT_START_LEVEL)
        showing = true
        input = ""
        bestLevel = 0
        seconds = 0
        finished = false
        wrong = false
    }

    // 展示 2 秒后隐藏，进入作答阶段
    LaunchedEffect(roundKey, sequence, showing) {
        if (showing) {
            delay(2000)
            showing = false
        }
    }

    LaunchedEffect(roundKey, finished) {
        while (!finished) {
            delay(1000)
            if (!finished) seconds += 1
        }
    }

    LaunchedEffect(finished) {
        if (finished) onFinish(bestLevel, DIGIT_MAX_LEVEL, seconds)
    }

    if (finished) {
        RoundFinishedDialog(
            title = "数字记忆结束",
            score = bestLevel,
            maxScore = DIGIT_MAX_LEVEL,
            seconds = seconds,
            onPlayAgain = { roundKey += 1 },
        )
    }

    GameCard(
        title = "数字记忆",
        hint = "看清数字，记住顺序，再按顺序点出来",
        status = "当前 $level 位 · 最高通过 $bestLevel 位 · 用时 ${seconds} 秒",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (showing) Primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (showing) sequence else if (input.isEmpty()) "请按顺序输入" else input,
                        fontSize = if (showing) 30.sp else 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (showing) Primary else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (showing) {
                Text(
                    text = "记住这串数字…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StateInfo,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            } else {
                Text(
                    text = if (wrong) "记错啦，再来一局吧" else "已输入 ${input.length} / ${sequence.length} 位",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (wrong) StateError else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }

            val keypad = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("删除", "0", "确定"),
            )
            keypad.forEach { rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowKeys.forEach { key ->
                        val isAction = key == "删除" || key == "确定"
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !showing && !wrong) {
                                    when (key) {
                                        "删除" -> input = input.dropLast(1)
                                        "确定" -> {
                                            if (input == sequence) {
                                                bestLevel = maxOf(bestLevel, level)
                                                if (level >= DIGIT_MAX_LEVEL) {
                                                    finished = true
                                                } else {
                                                    level += 1
                                                    sequence = newDigitSequence(level)
                                                    input = ""
                                                    showing = true
                                                }
                                            } else {
                                                wrong = true
                                                if (bestLevel >= DIGIT_START_LEVEL) {
                                                    // 已通过至少一轮，保留成绩并结束
                                                    finished = true
                                                }
                                            }
                                        }
                                        else -> if (input.length < sequence.length) input += key
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isAction -> StateInfo.copy(alpha = 0.12f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = key,
                                    style = if (isAction) MaterialTheme.typography.bodyMedium
                                    else MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAction) StateInfo else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            if (wrong && !finished) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Button(
                        onClick = { roundKey += 1 },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("重新开始")
                    }
                }
            }
        }
    }
}

// ==================== 通用小部件 ====================

@Composable
private fun GameCard(
    title: String,
    hint: String,
    status: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            content()
        }
    }
}

@Composable
private fun RoundFinishedDialog(
    title: String,
    score: Int,
    maxScore: Int,
    seconds: Int,
    onPlayAgain: () -> Unit,
) {
    val praise = when {
        maxScore <= 0 -> "继续加油"
        score * 100 / maxScore >= 90 -> "太棒了，反应真好！"
        score * 100 / maxScore >= 60 -> "不错，再练一练更棒"
        else -> "慢慢来，明天会更好"
    }
    AlertDialog(
        onDismissRequest = { },
        shape = RoundedCornerShape(20.dp),
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "$score / $maxScore 分",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Primary,
                )
                Text(
                    text = "用时 ${seconds} 秒",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = praise,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StateSuccess,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onPlayAgain) {
                Text("再玩一局", color = Primary, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@Composable
private fun RecentRecordCard(records: List<com.example.silvercareapp.data.model.CognitiveRecord>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "最近训练",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            records.forEach { record ->
                val meta = gameMeta(record.gameType)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = meta.second, fontSize = 18.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = meta.first,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${record.score} / ${record.maxScore} 分",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Primary,
                        )
                        Text(
                            text = record.createdAt?.formatRecordTime() ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun String.formatRecordTime(): String {
    return try {
        val normalized = replace("T", " ")
        if (normalized.length >= 16) {
            val date = normalized.substring(0, 10)
            val time = normalized.substring(11, 16)
            "$date $time"
        } else {
            normalized
        }
    } catch (e: Exception) {
        this
    }
}
