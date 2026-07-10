package com.gamecollection.data.repository

import com.gamecollection.data.db.AppDatabase
import com.gamecollection.data.db.entity.GameRecordEntity
import com.gamecollection.data.db.entity.UserEntity
import com.gamecollection.domain.model.Difficulty
import com.gamecollection.domain.model.GameMode
import kotlinx.coroutines.flow.Flow

class GameRepository(private val db: AppDatabase) {

    // ── 用户 ──

    fun getUser(): Flow<UserEntity?> = db.userDao().getUser()

    suspend fun getOrCreateUser(): UserEntity {
        val existing = db.userDao().getUserSync()
        if (existing != null) return existing
        val user = UserEntity()
        db.userDao().upsertUser(user)
        return user
    }

    suspend fun updateStars(stars: Int) = db.userDao().updateStars(stars)

    suspend fun updateNickname(name: String) = db.userDao().updateNickname(name)

    suspend fun updateSound(enabled: Boolean) = db.userDao().updateSound(enabled)

    suspend fun updateAnimation(enabled: Boolean) = db.userDao().updateAnimation(enabled)

    suspend fun updateChessTheme(theme: String) = db.userDao().updateChessTheme(theme)

    // ── 游戏记录 ──

    fun getAllRecords() = db.gameRecordDao().getAllRecords()

    suspend fun saveGameRecord(
        mode: GameMode,
        difficulty: Difficulty? = null,
        result: String,
        playerStone: String,
        steps: Int,
        starsEarned: Int = 0
    ) {
        val record = GameRecordEntity(
            gameType = "gomoku",
            mode = if (mode == GameMode.PVP) "pvp" else "pve",
            difficulty = difficulty?.name?.lowercase() ?: "none",
            result = result,
            playerStone = playerStone,
            steps = steps,
            starsEarned = starsEarned
        )
        db.gameRecordDao().insertRecord(record)
    }

    suspend fun getWinCount() = db.gameRecordDao().getWinCount()

    suspend fun getTotalStars() = db.gameRecordDao().getTotalStarsEarned() ?: 0

    suspend fun getHardWinCount() = db.gameRecordDao().getHardWinCount()

    // ── 成就 ──

    fun getAllAchievements() = db.achievementDao().getAllAchievements()

    suspend fun unlockAchievement(id: String) = db.achievementDao().unlockAchievement(id)

    suspend fun checkAndUnlockAchievements(winCount: Int, hardWinCount: Int) {
        if (winCount >= 1) db.achievementDao().unlockAchievement("first_game")
        if (winCount >= 1) db.achievementDao().unlockAchievement("first_blood")
        if (winCount >= 10) db.achievementDao().unlockAchievement("win_10")
        if (hardWinCount >= 1) db.achievementDao().unlockAchievement("beat_hard")
    }
}