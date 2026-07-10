package com.gamecollection.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val nickname: String = "小朋友",
    val avatar: String = "🐰",
    val stars: Int = 0,
    val level: Int = 1,
    val soundEnabled: Boolean = true,
    val animationEnabled: Boolean = true,
    val chessTheme: String = "PANDA_RABBIT",
    val createTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_record")
data class GameRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameType: String = "gomoku",
    val mode: String = "pve",          // pve / pvp
    val difficulty: String = "normal",  // easy / normal / hard
    val result: String = "none",        // black_win / white_win / draw
    val playerStone: String = "black",
    val steps: Int = 0,
    val duration: Long = 0,             // 毫秒
    val starsEarned: Int = 0,
    val createTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievement")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean = false,
    val unlockTime: Long = 0
)