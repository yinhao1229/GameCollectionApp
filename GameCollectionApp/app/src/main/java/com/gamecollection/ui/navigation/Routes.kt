package com.gamecollection.ui.navigation

/** 导航路由定义 */
object Routes {
    const val HOME = "home"
    const val GOMOKU_MODE_SELECT = "gomoku_mode_select"
    const val GOMOKU_DIFFICULTY = "gomoku_difficulty"
    const val GOMOKU_GAME = "gomoku_game/{mode}/{difficulty}"
    const val SETTINGS = "settings"

    fun gameRoute(mode: String, difficulty: String = "normal") =
        "gomoku_game/$mode/$difficulty"
}