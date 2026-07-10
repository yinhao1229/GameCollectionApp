package com.gamecollection.domain.model

/** 游戏模式 */
enum class GameMode {
    PVP,       // 双人对战
    PVE        // 人机对战
}

/** AI 难度 */
enum class Difficulty(val label: String, val emoji: String) {
    EASY("简单", "🌱"),
    NORMAL("普通", "🌸"),
    HARD("困难", "🔥")
}

/** 棋子颜色 */
enum class Stone(val symbol: String) {
    BLACK("🐼"),
    WHITE("🐰");

    val opponent: Stone get() = if (this == BLACK) WHITE else BLACK
}

/** 游戏结果 */
enum class GameResult {
    NONE, BLACK_WIN, WHITE_WIN, DRAW
}

/** 棋盘坐标 */
data class Position(val x: Int, val y: Int)

/** 落子记录 */
data class Move(
    val position: Position,
    val stone: Stone,
    val moveNumber: Int
)

/** 成就 */
data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean = false
)

/** 游戏主题 */
enum class ChessTheme(val label: String, val blackEmoji: String, val whiteEmoji: String) {
    PANDA_RABBIT("默认", "🐼", "🐰"),
    CANDY("糖果", "🍬", "🍭"),
    FOREST("森林", "🐻", "🦊"),
    SPACE("太空", "🌍", "⭐")
}