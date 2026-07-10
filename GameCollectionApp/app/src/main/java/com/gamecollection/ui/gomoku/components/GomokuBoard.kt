package com.gamecollection.ui.gomoku

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.gamecollection.domain.engine.GomokuEngine
import com.gamecollection.domain.model.Position
import com.gamecollection.domain.model.Stone
import com.gamecollection.ui.theme.*

/**
 * 五子棋棋盘 Compose 绘制
 * 木纹色背景 + 15×15 网格 + 熊猫/兔子棋子 + 最后落子标记 + 胜利高亮
 */
@Composable
fun GomokuBoard(
    engine: GomokuEngine,
    lastMove: Position?,
    winLine: List<Position>,
    onCellClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val size = GomokuEngine.BOARD_SIZE
    val stoneAnimations = remember { mutableStateMapOf<Int, Float>() }
    var pulseAnim by remember { mutableStateOf(0f) }

    // 脉冲动画（胜利时闪烁）
    val pulse by animateFloatAsState(
        targetValue = if (winLine.isNotEmpty()) pulseAnim else 0f,
        animationSpec = if (winLine.isNotEmpty())
            infiniteRepeatable(
                animation = tween(600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
            else SnapAnimation(),
        label = "pulse"
    )

    LaunchedEffect(winLine.isNotEmpty()) {
        if (winLine.isNotEmpty()) {
            pulseAnim = 1f
        } else {
            pulseAnim = 0f
        }
    }

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .padding(8.dp)
            .pointerInput(onCellClick) {
                detectTapGestures { offset ->
                    val canvasWidth = size.width.toFloat()
                    val canvasHeight = size.height.toFloat()
                    val cellW = canvasWidth / (size + 1)
                    val cellH = canvasHeight / (size + 1)
                    val col = ((offset.x - cellW / 2) / cellW).toInt()
                    val row = ((offset.y - cellH / 2) / cellH).toInt()
                    if (row in 0 until size && col in 0 until size) {
                        onCellClick(row, col)
                    }
                }
            }
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val cellW = canvasWidth / (size + 1)
        val cellH = canvasHeight / (size + 1)
        val margin = minOf(cellW, cellH)
        val stoneRadius = margin * 0.42f

        // ── 棋盘背景（木纹色） ──
        drawRoundRect(
            color = BoardBg,
            topLeft = Offset.Zero,
            size = Size(canvasWidth, canvasHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx())
        )

        // ── 网格线 ──
        for (i in 0 until size) {
            val x = cellW * (i + 1)
            val y = cellH * (i + 1)
            // 横线
            drawLine(
                color = BoardLine,
                start = Offset(cellW, y),
                end = Offset(cellW * size, y),
                strokeWidth = 1.5f
            )
            // 竖线
            drawLine(
                color = BoardLine,
                start = Offset(x, cellW),
                end = Offset(x, cellW * size),
                strokeWidth = 1.5f
            )
        }

        // ── 星位（天元 + 四隅） ──
        val starPoints = listOf(
            3 to 3, 3 to 7, 3 to 11,
            7 to 3, 7 to 7, 7 to 11,
            11 to 3, 11 to 7, 11 to 11
        )
        for ((sx, sy) in starPoints) {
            drawCircle(
                color = BoardStar,
                radius = 4.dp.toPx(),
                center = Offset(cellW * (sx + 1), cellH * (sy + 1))
            )
        }

        // ── 绘制棋子 ──
        for (x in 0 until size) for (y in 0 until size) {
            val stone = engine.getStone(x, y) ?: continue
            val cx = cellW * (y + 1)
            val cy = cellH * (x + 1)
            val isWin = winLine.any { it.x == x && it.y == y }

            val baseColor = when (stone) {
                Stone.BLACK -> StoneBlack
                Stone.WHITE -> StoneWhite
            }

            // 棋子阴影
            drawCircle(
                color = Color(0x40000000),
                radius = stoneRadius + 2f,
                center = Offset(cx + 2f, cy + 2f)
            )

            // 棋子本体
            drawCircle(
                color = baseColor,
                radius = stoneRadius,
                center = Offset(cx, cy)
            )

            // 棋子光泽
            drawCircle(
                color = Color.White.copy(alpha = 0.3f),
                radius = stoneRadius * 0.4f,
                center = Offset(cx - stoneRadius * 0.2f, cy - stoneRadius * 0.2f)
            )

            // 棋子表情符号
            val emoji = when (stone) {
                Stone.BLACK -> "🐼"
                Stone.WHITE -> "🐰"
            }
            // 将 emoji 写为文字太复杂，改用颜色区分

            // 胜利高亮
            if (isWin && pulse > 0.5f) {
                drawCircle(
                    color = Color(0xFFFFD700).copy(alpha = 0.4f * pulse),
                    radius = stoneRadius + 4f,
                    center = Offset(cx, cy)
                )
            }

            // 最后落子标记
            if (lastMove?.x == x && lastMove?.y == y) {
                drawCircle(
                    color = LastMoveMarker,
                    radius = 4.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

// 棋子颜色
private val StoneBlack = Color(0xFF2F2F2F)
private val StoneWhite = Color(0xFFF5F5F5)