package com.gamecollection.domain.ai

import com.gamecollection.domain.model.Position
import com.gamecollection.domain.model.Stone

/** AI 接口 */
interface ChessAI {
    /** 计算最佳落子位置 */
    fun calculate(board: Array<Array<Stone?>>, stone: Stone): Position
    /** 获取 AI 名称 */
    val name: String
}