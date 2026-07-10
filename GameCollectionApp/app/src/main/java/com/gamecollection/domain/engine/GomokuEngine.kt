package com.gamecollection.domain.engine

import com.gamecollection.domain.model.Position
import com.gamecollection.domain.model.Stone
import com.gamecollection.domain.model.GameResult

/**
 * 五子棋引擎 — 棋盘状态 + 规则 + 胜负判定
 * 15×15 标准棋盘，坐标 (0..14, 0..14)
 */
class GomokuEngine {

    companion object {
        const val BOARD_SIZE = 15
    }

    /** 棋盘状态：null=空, Stone.BLACK, Stone.WHITE */
    private val board = Array(BOARD_SIZE) { arrayOfNulls<Stone>(BOARD_SIZE) }

    /** 落子历史 */
    private val history = mutableListOf<Position>()

    /** 当前玩家 */
    var currentPlayer: Stone = Stone.BLACK
        private set

    /** 游戏结果 */
    var result: GameResult = GameResult.NONE
        private set

    /** 胜利棋子列表（高亮用） */
    var winLine: List<Position> = emptyList()
        private set

    val isGameOver: Boolean get() = result != GameResult.NONE
    val totalMoves: Int get() = history.size

    // ── 核心操作 ──

    /** 落子，返回是否成功 */
    fun placeStone(x: Int, y: Int): Boolean {
        if (!isValidMove(x, y)) return false
        board[x][y] = currentPlayer
        history.add(Position(x, y))

        if (checkWin(x, y, currentPlayer)) {
            result = if (currentPlayer == Stone.BLACK) GameResult.BLACK_WIN
            else GameResult.WHITE_WIN
        } else if (totalMoves == BOARD_SIZE * BOARD_SIZE) {
            result = GameResult.DRAW
        } else {
            currentPlayer = currentPlayer.opponent
        }
        return true
    }

    /** 悔棋（撤回上一步） */
    fun undo(): Boolean {
        if (history.isEmpty()) return false
        val last = history.removeLast()
        board[last.x][last.y] = null
        // 如果游戏已结束，重置状态
        if (isGameOver) {
            result = GameResult.NONE
            winLine = emptyList()
        }
        currentPlayer = currentPlayer.opponent
        return true
    }

    /** 悔棋两步（人机模式用） */
    fun undoTwo(): Boolean {
        val first = undo()
        val second = undo()
        return first || second
    }

    /** 重置棋盘 */
    fun reset() {
        for (i in 0 until BOARD_SIZE)
            for (j in 0 until BOARD_SIZE)
                board[i][j] = null
        history.clear()
        currentPlayer = Stone.BLACK
        result = GameResult.NONE
        winLine = emptyList()
    }

    // ── 查询 ──

    fun getStone(x: Int, y: Int): Stone? = board[x][y]

    fun getBoard(): Array<Array<Stone?>> = board

    /** 获取棋盘副本（AI 用） */
    fun getBoardCopy(): Array<Array<Stone?>> {
        return Array(BOARD_SIZE) { i -> board[i].copyOf() }
    }

    fun isValidMove(x: Int, y: Int): Boolean {
        return x in 0 until BOARD_SIZE &&
                y in 0 until BOARD_SIZE &&
                board[x][y] == null &&
                !isGameOver
    }

    fun getLastMove(): Position? = history.lastOrNull()

    // ── 胜负判定 ──

    /** 检查 (x,y) 处是否形成五子连珠 */
    private fun checkWin(x: Int, y: Int, stone: Stone): Boolean {
        val directions = arrayOf(
            1 to 0,   // 水平
            0 to 1,   // 垂直
            1 to 1,   // 主对角线
            1 to -1   // 副对角线
        )

        for ((dx, dy) in directions) {
            val line = mutableListOf(Position(x, y))
            // 正向延伸
            var cx = x + dx; var cy = y + dy
            while (cx in 0 until BOARD_SIZE && cy in 0 until BOARD_SIZE && board[cx][cy] == stone) {
                line.add(Position(cx, cy))
                cx += dx; cy += dy
            }
            // 反向延伸
            cx = x - dx; cy = y - dy
            while (cx in 0 until BOARD_SIZE && cy in 0 until BOARD_SIZE && board[cx][cy] == stone) {
                line.add(Position(cx, cy))
                cx -= dx; cy -= dy
            }

            if (line.size >= 5) {
                winLine = line
                return true
            }
        }
        return false
    }

    // ── 棋型评分（AI 用） ──

    /**
     * 评估某个位置对指定玩家的评分
     * 方向：水平(0)、垂直(1)、主对角线(2)、副对角线(3)
     */
    fun evaluatePosition(x: Int, y: Int, stone: Stone): Int {
        if (board[x][y] != null) return 0
        var score = 0
        val directions = arrayOf(
            1 to 0, 0 to 1, 1 to 1, 1 to -1
        )
        for ((dx, dy) in directions) {
            score += evaluateDirection(x, y, dx, dy, stone)
        }
        return score
    }

    private fun evaluateDirection(x: Int, y: Int, dx: Int, dy: Int, stone: Int): Int {
        // ... 简化版，完整评分在 AI 中实现
        return 0
    }
}

/** 棋盘评分表 */
object ScoreTable {
    // 棋型 → 分数
    const val FIVE = 100000       // 五连
    const val LIVE_FOUR = 10000   // 活四
    const val RUSH_FOUR = 5000    // 冲四
    const val LIVE_THREE = 1000   // 活三
    const val SLEEP_THREE = 100   // 眠三
    const val LIVE_TWO = 50       // 活二
    const val SLEEP_TWO = 10      // 眠二
}