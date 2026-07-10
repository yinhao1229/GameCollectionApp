package com.gamecollection.domain.ai

import com.gamecollection.domain.engine.GomokuEngine
import com.gamecollection.domain.model.Position
import com.gamecollection.domain.model.Stone
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * 🔥 困难 AI
 *
 * 算法栈：
 * - Negamax + Alpha-Beta 剪枝
 * - Zobrist Hash + 置换表 (Transposition Table)
 * - 迭代加深 (Iterative Deepening)
 * - 走法排序 (Move Ordering)
 * - 棋型分级评估
 *
 * 参考：lihongxun945/gobang
 * 搜索深度：6~8
 */
class HardAI : ChessAI {

    override val name = "困难 AI"
    private val size = GomokuEngine.BOARD_SIZE

    // 搜索参数
    private var maxDepth = 6
    private var timeLimit = 2500L // ms
    private var startTime = 0L

    // Zobrist Hashing
    private val zobristTable = Array(size) { Array(size) { arrayOf(Random.nextLong(), Random.nextLong()) } }
    private var zobristKey = 0L

    // 置换表
    private val tt = mutableMapOf<Long, TTEntry>()
    private var ttHit = 0
    private var ttMiss = 0

    // 走法历史启发
    private val historyHeuristic = mutableMapOf<Long, Int>()

    // 棋型评分（AI 专用增强版）
    companion object {
        // 精确棋型评分
        private val PATTERN_SCORE = mapOf(
            "AAAAA" to 1000000,  // 五连
            " AAAA" to 500000,   // 活四（一侧空）
            "AAAA " to 500000,   // 活四（一侧空）
            "AAAAB" to 50000,    // 冲四
            "BAAAA" to 50000,    // 冲四
            " AAA" to 50000,     // 活三（特化）
            "AA AA" to 5000,     // 活三（跳）
            "A A A" to 5000,     // 活三（跳2）
            "A AA " to 3000,     // 眠三
            " AA A" to 3000,     // 眠三
            " AA " to 500,       // 活二
            "A A" to 300,        // 活二（跳）
            "A  A" to 100,       // 眠二
        )
    }

    override fun calculate(board: Array<Array<Stone?>>, stone: Stone): Position {
        startTime = System.currentTimeMillis()
        tt.clear()
        ttHit = 0; ttMiss = 0
        historyHeuristic.clear()

        // 重建 Zobrist Key
        rebuildZobrist(board)

        // 收集候选
        val candidates = getOrderedCandidates(board, stone)
        if (candidates.isEmpty()) return Position(7, 7)

        // 检查一步制胜
        for (pos in candidates) {
            board[pos.x][pos.y] = stone
            if (checkWin(board, pos.x, pos.y, stone)) {
                board[pos.x][pos.y] = null
                return pos
            }
            board[pos.x][pos.y] = null
        }

        // 检查必须阻挡
        val opp = stone.opponent
        for (pos in candidates) {
            board[pos.x][pos.y] = opp
            if (checkWin(board, pos.x, pos.y, opp)) {
                board[pos.x][pos.y] = null
                return pos
            }
            board[pos.x][pos.y] = null
        }

        // 迭代加深
        var bestMove = candidates.first()
        var bestScore = Int.MIN_VALUE

        for (depth in 2..maxDepth) {
            if (System.currentTimeMillis() - startTime > timeLimit) break

            for (pos in candidates) {
                board[pos.x][pos.y] = stone
                val score = negamax(board, depth, 1, Int.MIN_VALUE + 1, Int.MAX_VALUE - 1, stone, opp)
                board[pos.x][pos.y] = null

                if (score > bestScore) {
                    bestScore = score
                    bestMove = pos
                }
            }
        }

        return bestMove
    }

    private fun negamax(
        board: Array<Array<Stone?>>,
        depth: Int,
        color: Int,  // 1 or -1
        alpha: Int,
        beta: Int,
        myStone: Stone,
        opponent: Stone
    ): Int {
        var a = alpha
        var b = beta

        // 置换表查询
        val ttKey = zobristKey
        val ttEntry = tt[ttKey]
        if (ttEntry != null && ttEntry.depth >= depth) {
            ttHit++
            when (ttEntry.flag) {
                TTFlag.EXACT -> return ttEntry.score
                TTFlag.LOWER -> a = max(a, ttEntry.score)
                TTFlag.UPPER -> b = min(b, ttEntry.score)
            }
            if (a >= b) return ttEntry.score
        }

        if (depth == 0) {
            return color * evaluateBoard(board, myStone, opponent)
        }

        val candidates = getOrderedCandidates(board, if (color == 1) myStone else opponent)
        if (candidates.isEmpty()) return 0

        var bestScore = Int.MIN_VALUE + 1

        for ((i, pos) in candidates.withIndex()) {
            val currentStone = if (color == 1) myStone else opponent

            // Zobrist 更新
            zobristKey = zobristKey xor zobristTable[pos.x][pos.y][if (currentStone == Stone.BLACK) 0 else 1]
            board[pos.x][pos.y] = currentStone

            // 检查是否形成五连
            val win = checkWin(board, pos.x, pos.y, currentStone)

            val score = if (win) {
                // 越早赢分数越高
                1000000 - (maxDepth - depth) * 1000
            } else {
                -negamax(board, depth - 1, -color, -b, -a, myStone, opponent)
            }

            // 恢复
            board[pos.x][pos.y] = null
            zobristKey = zobristKey xor zobristTable[pos.x][pos.y][if (currentStone == Stone.BLACK) 0 else 1]

            // 历史启发
            historyHeuristic[hashPosition(pos.x, pos.y)] =
                (historyHeuristic[hashPosition(pos.x, pos.y)] ?: 0) + (1 shl depth)

            if (score > bestScore) {
                bestScore = score
            }
            a = max(a, score)
            if (a >= b) break
        }

        // 置换表存储
        val flag = when {
            bestScore <= alpha -> TTFlag.UPPER
            bestScore >= beta -> TTFlag.LOWER
            else -> TTFlag.EXACT
        }
        tt[ttKey] = TTEntry(bestScore, depth, flag)
        ttMiss++

        return bestScore
    }

    // ── 评估函数 ──

    private fun evaluateBoard(board: Array<Array<Stone?>>, myStone: Stone, opponent: Stone): Int {
        var score = 0
        // 遍历每个有棋子的位置
        for (x in 0 until size) for (y in 0 until size) {
            val stone = board[x][y] ?: continue
            val s = evaluatePoint(board, x, y, stone)
            score += if (stone == myStone) s else -s * 1.1 // 防守权重略高
        }
        return score.toInt()
    }

    private fun evaluatePoint(board: Array<Array<Stone?>>, x: Int, y: Int, stone: Stone): Double {
        var score = 0.0
        val dirs = arrayOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for ((dx, dy) in dirs) {
            val count = countDirection(board, x, y, dx, dy, stone)
            val openEnds = countOpenEnds(board, x, y, dx, dy, stone)
            score += scorePattern(count, openEnds)
        }
        return score
    }

    private fun countDirection(board: Array<Array<Stone?>>, x: Int, y: Int, dx: Int, dy: Int, stone: Stone): Int {
        var count = 1
        var cx = x + dx; var cy = y + dy
        while (cx in 0 until size && cy in 0 until size && board[cx][cy] == stone) { count++; cx += dx; cy += dy }
        cx = x - dx; cy = y - dy
        while (cx in 0 until size && cy in 0 until size && board[cx][cy] == stone) { count++; cx -= dx; cy -= dy }
        return count
    }

    private fun countOpenEnds(board: Array<Array<Stone?>>, x: Int, y: Int, dx: Int, dy: Int, stone: Stone): Int {
        var opens = 0
        // 正向末端
        var cx = x; var cy = y
        while (cx in 0 until size && cy in 0 until size && board[cx][cy] == stone) { cx += dx; cy += dy }
        if (cx in 0 until size && cy in 0 until size && board[cx][cy] == null) opens++
        // 反向末端
        cx = x; cy = y
        while (cx in 0 until size && cy in 0 until size && board[cx][cy] == stone) { cx -= dx; cy -= dy }
        if (cx in 0 until size && cy in 0 until size && board[cx][cy] == null) opens++
        return opens
    }

    private fun scorePattern(count: Int, openEnds: Int): Double = when {
        count >= 5 -> 1000000.0
        count == 4 && openEnds == 2 -> 50000.0  // 活四
        count == 4 && openEnds == 1 -> 5000.0   // 冲四
        count == 3 && openEnds == 2 -> 3000.0   // 活三
        count == 3 && openEnds == 1 -> 500.0    // 眠三
        count == 2 && openEnds == 2 -> 200.0    // 活二
        count == 2 && openEnds == 1 -> 50.0     // 眠二
        count == 1 && openEnds == 2 -> 10.0     // 活一
        else -> 0.0
    }

    // ── 辅助 ──

    private fun checkWin(board: Array<Array<Stone?>>, x: Int, y: Int, stone: Stone): Boolean {
        val dirs = arrayOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for ((dx, dy) in dirs) {
            var count = 1
            var cx = x + dx; var cy = y + dy
            while (cx in 0 until size && cy in 0 until size && board[cx][cy] == stone) { count++; cx += dx; cy += dy }
            cx = x - dx; cy = y - dy
            while (cx in 0 until size && cy in 0 until size && board[cx][cy] == stone) { count++; cx -= dx; cy -= dy }
            if (count >= 5) return true
        }
        return false
    }

    private fun getOrderedCandidates(board: Array<Array<Stone?>>, stone: Stone): List<Position> {
        val candidates = mutableListOf<Position>()
        val scores = mutableMapOf<Position, Int>()

        for (x in 0 until size) for (y in 0 until size) {
            if (board[x][y] != null) continue
            if (!hasNeighbor(board, x, y)) continue

            val pos = Position(x, y)

            // 启发式评分：基于周围棋型
            var heuristic = 0
            val dirs = arrayOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
            for ((dx, dy) in dirs) {
                heuristic += quickEvaluate(board, x, y, dx, dy, stone)
                heuristic += quickEvaluate(board, x, y, dx, dy, stone.opponent)
            }

            // 靠近中心加分
            val centerBonus = 10 - (Math.abs(x - 7) + Math.abs(y - 7))
            heuristic += max(0, centerBonus)

            // 历史启发加分
            heuristic += (historyHeuristic[hashPosition(x, y)] ?: 0) / 1000

            scores[pos] = heuristic
            candidates.add(pos)
        }

        return candidates.sortedByDescending { scores[it] }
    }

    private fun quickEvaluate(board: Array<Array<Stone?>>, x: Int, y: Int, dx: Int, dy: Int, stone: Stone): Int {
        var count = 0
        var cx = x + dx; var cy = y + dy
        while (cx in 0 until size && cy in 0 until size && board[cx][cy] == stone) { count++; cx += dx; cy += dy }
        cx = x - dx; cy = y - dy
        while (cx in 0 until size && cy in 0 until size && board[cx][cy] == stone) { count++; cx -= dx; cy -= dy }
        return when { count >= 3 -> 100; count == 2 -> 10; count == 1 -> 1; else -> 0 }
    }

    private fun hasNeighbor(board: Array<Array<Stone?>>, x: Int, y: Int): Boolean {
        for (dx in -2..2) for (dy in -2..2) {
            if (dx == 0 && dy == 0) continue
            val nx = x + dx; val ny = y + dy
            if (nx in 0 until size && ny in 0 until size && board[nx][ny] != null) return true
        }
        return false
    }

    // ── Zobrist ──

    private fun rebuildZobrist(board: Array<Array<Stone?>>) {
        zobristKey = 0L
        for (x in 0 until size) for (y in 0 until size) {
            val s = board[x][y] ?: continue
            zobristKey = zobristKey xor zobristTable[x][y][if (s == Stone.BLACK) 0 else 1]
        }
    }

    private fun hashPosition(x: Int, y: Int): Long = (x.toLong() shl 32) or y.toLong()
}

// ── 置换表 ──

private enum class TTFlag { EXACT, LOWER, UPPER }

private data class TTEntry(
    val score: Int,
    val depth: Int,
    val flag: TTFlag
)