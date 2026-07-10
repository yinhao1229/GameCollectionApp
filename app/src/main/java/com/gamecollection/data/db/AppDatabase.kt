package com.gamecollection.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.gamecollection.data.db.dao.AchievementDao
import com.gamecollection.data.db.dao.GameRecordDao
import com.gamecollection.data.db.dao.UserDao
import com.gamecollection.data.db.entity.AchievementEntity
import com.gamecollection.data.db.entity.GameRecordEntity
import com.gamecollection.data.db.entity.UserEntity

@Database(
    entities = [UserEntity::class, GameRecordEntity::class, AchievementEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun gameRecordDao(): GameRecordDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mengmeng_chess.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun prefillAchievements(db: AppDatabase) {
            val achievements = listOf(
                AchievementEntity("first_game", "🌱 初学者", "完成第一局游戏"),
                AchievementEntity("win_10", "⭐ 五子高手", "赢10局游戏"),
                AchievementEntity("beat_hard", "🏆 AI挑战者", "击败困难AI"),
                AchievementEntity("win_streak_3", "🔥 三连胜", "连续赢3局"),
                AchievementEntity("first_blood", "🎯 首胜", "第一次获胜"),
            )
            achievements.forEach { db.achievementDao().upsertAchievement(it) }
        }
    }
}