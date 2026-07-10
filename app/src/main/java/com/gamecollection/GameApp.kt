package com.gamecollection

import android.app.Application
import com.gamecollection.data.db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GameApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // 预填充成就数据
        appScope.launch {
            val db = AppDatabase.getInstance(this@GameApp)
            AppDatabase.prefillAchievements(db)
        }
    }
}