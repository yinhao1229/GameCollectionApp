package com.gamecollection.data.db.dao

import androidx.room.*
import com.gamecollection.data.db.entity.GameRecordEntity
import com.gamecollection.data.db.entity.UserEntity
import com.gamecollection.data.db.entity.AchievementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user WHERE id = 1")
    fun getUser(): Flow<UserEntity?>

    @Query("SELECT * FROM user WHERE id = 1")
    suspend fun getUserSync(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Query("UPDATE user SET stars = :stars WHERE id = 1")
    suspend fun updateStars(stars: Int)

    @Query("UPDATE user SET nickname = :nickname WHERE id = 1")
    suspend fun updateNickname(nickname: String)

    @Query("UPDATE user SET soundEnabled = :enabled WHERE id = 1")
    suspend fun updateSound(enabled: Boolean)

    @Query("UPDATE user SET animationEnabled = :enabled WHERE id = 1")
    suspend fun updateAnimation(enabled: Boolean)

    @Query("UPDATE user SET chessTheme = :theme WHERE id = 1")
    suspend fun updateChessTheme(theme: String)
}

@Dao
interface GameRecordDao {
    @Query("SELECT * FROM game_record ORDER BY createTime DESC")
    fun getAllRecords(): Flow<List<GameRecordEntity>>

    @Query("SELECT * FROM game_record ORDER BY createTime DESC LIMIT :limit")
    suspend fun getRecentRecords(limit: Int = 10): List<GameRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: GameRecordEntity)

    @Query("SELECT COUNT(*) FROM game_record WHERE result = 'black_win' OR result = 'white_win'")
    suspend fun getWinCount(): Int

    @Query("SELECT SUM(starsEarned) FROM game_record")
    suspend fun getTotalStarsEarned(): Int?

    @Query("SELECT COUNT(*) FROM game_record WHERE gameType = 'gomoku' AND difficulty = 'hard' AND (result = 'black_win' OR result = 'white_win')")
    suspend fun getHardWinCount(): Int

    @Query("DELETE FROM game_record")
    suspend fun clearAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievement")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievement WHERE isUnlocked = 1")
    suspend fun getUnlockedAchievements(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Query("UPDATE achievement SET isUnlocked = 1, unlockTime = :time WHERE id = :id")
    suspend fun unlockAchievement(id: String, time: Long = System.currentTimeMillis())
}