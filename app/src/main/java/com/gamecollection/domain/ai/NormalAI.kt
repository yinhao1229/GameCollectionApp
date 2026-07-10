package com.gamecollection.domain.ai

import com.gamecollection.domain.engine.GomokuEngine
import com.gamecollection.domain.engine.ScoreTable
import com.gamecollection.domain.model.Position
import com.gamecollection.domain.model.Stone
import kotlin.math.max
import kotlin.math.min

/**
 * 🌸 普通 AI
 * 算法：Alpha-Beta 剪枝 + 棋型评分
 * 搜索深度：4
 * 评估函数：基于棋型的评分表
 */
class NormalAI : ChessAI {

    override val name = "普通 AI"
    private val size = GomokuEngine.BOARD_SIZE
    private var searchDepth = 4

    override fun calculate(board: Array<Array<Stone?>>, stone: Stone): Position {
        val opponent = stone.opponent
        var bestScore = Int.MIN_VALUE
        var bestMove = Position(7, 7)

        // 收集候选位置（有邻居的空位）
        val candidates = getCandidates(board)

        // 如果棋盘为空，走天元
        if (candidates.isEmpty()) return Position(7, 7)

        // 逐个评估
        for (pos in candidates) {
            board[pos.x][pos.y] = stone
            val score = alphaBeta(board, searchDepth - 1, Int.MIN_VALUE, Int.MAX_VALUE, false, stone, opponent)
            board[pos.x][pos.y] = null

            if (score > bestScore) {
                bestScore = score
                bestMove = pos
            }
        }

        return bestMove
    }

    private fun alphaBeta(
        board: Array<Array<Stone?>>,
        depth: Int,
        alpha: Int,
        beta: Int,
        isMaximizing: Boolean,
        myStone: Stone,
        opponent: Stone
    ): Int {
        if (depth == 0) return evaluateBoard(board, myStone, opponent)

        val candidates = getCandidates(board)
        if (candidates.isEmpty()) return 0

        if (isMaximizing) {
            var maxEval = Int.MIN_VALUE
            for (pos in candidates) {
                board[pos.x][pos.y] = myStone
                val eval = alphaBeta(board, depth - 1, alpha, beta, false, myStone, opponent)
                board[pos.x][pos.y] = null
                maxEval = max(maxEval, eval)
                if (maxEval >= beta) break
            }
            return maxEval
        } else {
            var minEval = Int.MAX_VALUE
            for (pos in candidates) {
                board[pos.x][pos.y] = opponent
                val eval = alphaBeta(board, depth - 1, alpha, beta, true, myStone, opponent)
                board[pos.x][pos.y] = null
                minEval = min(minEval, eval)
                if (minEval <= alpha) break
            }
            return minEval
        }
    }

    /** 棋型评分评估 */
    private fun evaluateBoard(board: Array<Array<Stone?>>, myStone: Stone, opponent: Stone): Int {
        var score = 0
        for (x in 0 until size) for (y in 0 until size) {
            val stone = board[x][y] ?: continue
            val s = if (stone == myStone) evaluatePoint(board, x, y, myStone)
                    else -evaluatePoint(board, x, y, opponent)
            score += s
        }
        return score
    }

    /** 评估某一位置棋子的价值 */
    private fun evaluatePoint(board: Array<Array<Stone?>>, x: Int, y: Int, stone: Stone): Int {
        var score = 0
        val dirs = arrayOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for ((dx, dy) in dirs) {
            val pattern = analyzeDirection(board, x, y, dx, dy, stone)
            score += patternScore(pattern)
        }
        return score
    }

    /** 分析某方向棋型 */
    private fun analyzeDirection(board: Array<Array<Stone?>>, x: Int, y: Int, dx: Int, dy: Int, stone: Stone): String {
        val sb = StringBuilder("C") // Center = 当前棋子
        // 正向
        var cx = x + dx; var cy = y + dy
        var forward = true
        while (cx in 0 until size && cy in 0 until size && forward) {
            when (board[cx][cy]) {
                stone -> sb.append("S") // Same
                null -> { sb.append("E"); forward = false } // Empty
                else -> { sb.append("O"); forward = false } // Opposite
            }
            cx += dx; cy += dy
        }
        // 反向
        val rev = sb.reverse().toString()
        cx = x - dx; cy = y - dy
        var backward = true
        while (cx in 0 until size && cy in 0 until size && backward) {
            when (board[cx][cy]) {
                stone -> rev.plus("S")
                null -> { rev.plus("E"); backward = false }
                else -> { rev.plus("O"); backward = false }
            }
            cx -= dx; cy -= dy
        }
        return rev.toString()
    }

    private fun patternScore(pattern: String): Int = when {
        "SSSSS" in pattern -> ScoreTable.FIVE
        "SSSSE" in pattern || "ESSSS" in pattern -> ScoreTable.LIVE_FOUR
        "SSS" in pattern && "E" in pattern -> ScoreTable.LIVE_THREE
        "SS" in pattern && "E" in pattern -> ScoreTable.LIVE_TWO
        else -> 0
    }

    /** 收集候选位置（有邻居的空位） */
    private fun getCandidates(board: Array<Array<Stone?>>): List<Position> {
        val candidates = mutableListOf<Position>()
        for (x in 0 until size) for (y in 0 until size) {
            if (board[x][y] != null) continue
            if (hasNeighbor(board, x, y)) {
                candidates.add(Position(x, y))
            }
        }
        return candidates.sortedByDescending { centerDist(it) }
    }

    private fun hasNeighbor(board: Array<Array<Stone?>>, x: Int, y: Int): Boolean {
        for (dx in -2..2) for (dy in -2..2) {
            if (dx == 0 && dy == 0) continue
            val nx = x + dx; val ny = y + dy
            if (nx in 0 until size && ny in 0 until size && board[nx][ny] != null) return true
        }
        return false
    }

    private fun centerDist(pos: Position): Int {
        val cx = 7; val cy = 7
        return -(Math.abs(pos.x - cx) + Math.abs(pos.y - cy))
    }
}