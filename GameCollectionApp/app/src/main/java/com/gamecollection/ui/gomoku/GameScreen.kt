package com.gamecollection.ui.gomoku

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamecollection.domain.engine.GomokuEngine
import com.gamecollection.domain.model.*
import com.gamecollection.ui.gomoku.components.GomokuBoard
import com.gamecollection.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 五子棋游戏主界面
 * 整合引擎、AI、棋盘绘制、状态管理
 */
@Composable
fun GameScreen(
    engine: GomokuEngine,
    mode: GameMode,
    difficulty: Difficulty? = null,
    onGameEnd: (GameResult, Int) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var currentPlayer by remember { mutableStateOf(Stone.BLACK) }
    var isAiThinking by remember { mutableStateOf(false) }
    var lastMove by remember { mutableStateOf<Position?>(null) }
    var winLine by remember { mutableStateOf<List<Position>>(emptyList()) }
    var gameResult by remember { mutableStateOf<GameResult?>(null) }
    var showResult by remember { mutableStateOf(false) }

    // AI 实例
    val ai = remember {
        if (mode == GameMode.PVE && difficulty != null) {
            when (difficulty) {
                Difficulty.EASY -> com.gamecollection.domain.ai.SimpleAI()
                Difficulty.NORMAL -> com.gamecollection.domain.ai.NormalAI()
                Difficulty.HARD -> com.gamecollection.domain.ai.HardAI()
            }
        } else null
    }

    val aiPlayer = if (ai != null) Stone.WHITE else null
    val humanPlayer = if (ai != null) Stone.BLACK else null

    // 落子处理
    fun handleMove(x: Int, y: Int) {
        if (engine.isGameOver) return
        if (isAiThinking) return

        if (engine.placeStone(x, y)) {
            lastMove = engine.getLastMove()
            currentPlayer = engine.currentPlayer

            if (engine.isGameOver) {
                winLine = engine.winLine
                gameResult = engine.result
                showResult = true
                onGameEnd(engine.result, engine.totalMoves)
                return
            }

            // AI 走棋
            if (ai != null && engine.currentPlayer == aiPlayer && !engine.isGameOver) {
                isAiThinking = true
                scope.launch {
                    delay(500) // 延迟，让玩家看到落子效果
                    val board = engine.getBoardCopy()
                    val move = ai.calculate(board, aiPlayer)
                    if (engine.placeStone(move.x, move.y)) {
                        lastMove = engine.getLastMove()
                        currentPlayer = engine.currentPlayer
                        if (engine.isGameOver) {
                            winLine = engine.winLine
                            gameResult = engine.result
                            showResult = true
                            onGameEnd(engine.result, engine.totalMoves)
                        }
                    }
                    isAiThinking = false
                }
            }
        }
    }

    // 悔棋
    fun handleUndo() {
        if (engine.totalMoves == 0 || isAiThinking) return
        if (mode == GameMode.PVP) {
            engine.undo()
        } else {
            engine.undoTwo()
        }
        lastMove = engine.getLastMove()
        currentPlayer = engine.currentPlayer
        winLine = emptyList()
        gameResult = null
        showResult = false
    }

    // 重新开始
    fun handleRestart() {
        engine.reset()
        currentPlayer = Stone.BLACK
        isAiThinking = false
        lastMove = null
        winLine = emptyList()
        gameResult = null
        showResult = false
    }

    // ── 主界面 ──
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PinkBackground)
    ) {
        // 顶部工具栏
        Toolbar(
            title = "五子棋",
            onBack = onBack,
            onUndo = { handleUndo() },
            undoEnabled = engine.totalMoves > 0 && !isAiThinking
        )

        // 状态栏
        StatusBar(
            currentPlayer = currentPlayer,
            isAiThinking = isAiThinking,
            mode = mode
        )

        // 棋盘
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            GomokuBoard(
                engine = engine,
                lastMove = lastMove,
                winLine = winLine,
                onCellClick = { x, y -> handleMove(x, y) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 底部按钮
        BottomActionBar(
            onRestart = { handleRestart() },
            onModeChange = onBack,
            mode = mode,
            difficulty = difficulty
        )
    }

    // 结果弹窗
    if (showResult && gameResult != null) {
        GameResultDialog(
            result = gameResult!!,
            onRestart = { handleRestart() },
            onBack = onBack
        )
    }
}

@Composable
private fun Toolbar(
    title: String,
    onBack: () -> Unit,
    onUndo: () -> Unit,
    undoEnabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(PinkPrimary)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onBack) {
            Text("←", fontSize = 24.sp, color = TextLight)
        }
        Spacer(Modifier.weight(1f))
        Text(
            title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextLight
        )
        Spacer(Modifier.weight(1f))
        TextButton(
            onClick = onUndo,
            enabled = undoEnabled
        ) {
            Text(
                "↩ 悔棋",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (undoEnabled) TextLight else TextLight.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
private fun StatusBar(
    currentPlayer: Stone,
    isAiThinking: Boolean,
    mode: GameMode
) {
    val statusText = when {
        isAiThinking -> "🤔 AI思考中…"
        mode == GameMode.PVP -> "👫 ${currentPlayer.symbol} 走棋"
        else -> "🤖 ${currentPlayer.symbol} 走棋"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(PinkPrimaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = statusText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PinkOnPrimaryContainer
        )
    }
}

@Composable
private fun BottomActionBar(
    onRestart: () -> Unit,
    onModeChange: () -> Unit,
    mode: GameMode,
    difficulty: Difficulty?
) {
    val modeLabel = when {
        mode == GameMode.PVP -> "👫 双人"
        difficulty != null -> "${difficulty.emoji} ${difficulty.label}"
        else -> "🤖 对战"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = CardActiveBg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 重新开始
            Button(
                onClick = onRestart,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
            ) {
                Text("🔄 重新开始", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            // 模式切换
            OutlinedButton(
                onClick = onModeChange,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkTertiary)
            ) {
                Text(modeLabel, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GameResultDialog(
    result: GameResult,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    val (title, message, emoji) = when (result) {
        GameResult.BLACK_WIN -> Triple("🎉 恭喜获胜！", "🐼 熊猫棋获胜！", "🎉")
        GameResult.WHITE_WIN -> Triple("🎉 恭喜获胜！", "🐰 兔子棋获胜！", "🎉")
        GameResult.DRAW -> Triple("🤝 平局", "棋逢对手！", "🤝")
        else -> return
    }

    AlertDialog(
        onDismissRequest = {},
        title = {
            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "⭐ +10",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PinkPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = message,
                    fontSize = 16.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onRestart,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
            ) {
                Text("继续游戏", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onBack) {
                Text("返回大厅", color = TextMuted)
            }
        }
    )
}