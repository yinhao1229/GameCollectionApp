package com.gamecollection.ui.gomoku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gamecollection.data.repository.GameRepository
import com.gamecollection.domain.ai.ChessAI
import com.gamecollection.domain.ai.HardAI
import com.gamecollection.domain.ai.NormalAI
import com.gamecollection.domain.ai.SimpleAI
import com.gamecollection.domain.engine.GomokuEngine
import com.gamecollection.domain.model.*

class GomokuViewModel(
    private val repository: GameRepository
) : ViewModel() {

    val engine = GomokuEngine()

    private var currentMode: GameMode = GameMode.PVE
    private var currentDifficulty: Difficulty = Difficulty.NORMAL
    private var isFirstGame = true

    fun getAI(difficulty: Difficulty): ChessAI = when (difficulty) {
        Difficulty.EASY -> SimpleAI()
        Difficulty.NORMAL -> NormalAI()
        Difficulty.HARD -> HardAI()
    }

    fun setMode(mode: GameMode) {
        currentMode = mode
    }

    fun setDifficulty(difficulty: Difficulty) {
        currentDifficulty = difficulty
        engine.reset()
    }

    fun startGame() {
        engine.reset()
    }

    suspend fun onGameEnd(result: GameResult, steps: Int) {
        val starsEarned = if (result == GameResult.BLACK_WIN || result == GameResult.WHITE_WIN) {
            val bonus = if (isFirstGame) 20 else 10
            isFirstGame = false
            bonus
        } else 0

        repository.saveGameRecord(
            mode = currentMode,
            difficulty = currentDifficulty,
            result = result.name.lowercase(),
            playerStone = "black",
            steps = steps,
            starsEarned = starsEarned
        )

        // 更新星星
        val currentStars = repository.getTotalStars()
        repository.updateStars(currentStars + starsEarned)

        // 检查成就
        val winCount = repository.getWinCount()
        val hardWinCount = repository.getHardWinCount()
        repository.checkAndUnlockAchievements(winCount, hardWinCount)
    }

    class Factory(private val repository: GameRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GomokuViewModel(repository) as T
        }
    }
}