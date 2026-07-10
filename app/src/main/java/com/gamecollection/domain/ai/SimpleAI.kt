package com.gamecollection.domain.ai

import com.gamecollection.domain.engine.GomokuEngine
import com.gamecollection.domain.model.Position
import com.gamecollection.domain.model.Stone
import kotlin.random.Random

/**
 * 🌱 简单 AI
 * 策略：随机选择 + 基础防守（阻挡对方活三/冲四）
 * 搜索深度：2
 */
class SimpleAI : ChessAI {

    override val name = "简单 AI"

    override fun calculate(board: Array<Array<Stone?>>, stone: Stone): Position {
        val opponent = stone.opponent
        val size = GomokuEngine.BOARD_SIZE

        // 1. 检查自己能否赢（五连）
        for (x in 0 until size) for (y in 0 until size) {
            if (board[x][y] != null) continue
            board[x][y] = stone
            if (checkFive(board, x, y, stone)) {
                board[x][y] = null
                return Position(x, y)
            }
            board[x][y] = null
        }

        // 2. 检查对手能否赢 → 必须阻挡
        for (x in 0 until size) for (y in 0 until size) {
            if (board[x][y] != null) continue
            board[x][y] = opponent
            if (checkFive(board, x, y, opponent)) {
                board[x][y] = null
                return Position(x, y)
            }
            board[x][y] = null
        }

        // 3. 收集所有空位，随机选一个
        val empty = mutableListOf<Position>()
        for (x in 0 until size) for (y in 0 until size) {
            if (board[x][y] == null) empty.add(Position(x, y))
        }

        // 有棋子旁边优先（不选太偏的位置）
        val near = empty.filter { hasNeighbor(board, it.x, it.y) }
        return if (near.isNotEmpty()) near[Random.nextInt(near.size)]
        else empty[Random.nextInt(empty.size)]
    }

    private fun checkFive(board: Array<Array<Stone?>>, x: Int, y: Int, stone: Stone): Boolean {
        val dirs = arrayOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for ((dx, dy) in dirs) {
            var count = 1
            var cx = x + dx; var cy = y + dy
            while (cx in 0..14 && cy in 0..14 && board[cx][cy] == stone) { count++; cx += dx; cy += dy }
            cx = x - dx; cy = y - dy
            while (cx in 0..14 && cy in 0..14 && board[cx][cy] == stone) { count++; cx -= dx; cy -= dy }
            if (count >= 5) return true
        }
        return false
    }

    private fun hasNeighbor(board: Array<Array<Stone?>>, x: Int, y: Int, range: Int = 1): Boolean {
        for (dx in -range..range) for (dy in -range..range) {
            if (dx == 0 && dy == 0) continue
            val nx = x + dx; val ny = y + dy
            if (nx in 0..14 && ny in 0..14 && board[nx][ny] != null) return true
        }
        return false
    }
}