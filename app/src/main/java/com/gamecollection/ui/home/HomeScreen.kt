package com.gamecollection.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamecollection.ui.components.GameCard
import com.gamecollection.ui.components.StarBar
import com.gamecollection.ui.theme.*

// 游戏条目
private data class GameEntry(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val isActive: Boolean
)

private val games = listOf(
    GameEntry("gomoku", "♟", "五子棋", "人机对战 · 双人对战 · 悔棋", isActive = true),
    GameEntry("xiangqi", "🀄", "中国象棋", "大人气棋类 · 正在开发中", isActive = false),
    GameEntry("junqi", "⚑", "军棋", "策略对战 · 正在开发中", isActive = false),
    GameEntry("weiqi", "⚫", "围棋", "经典棋类 · 正在规划中", isActive = false),
    GameEntry("tiaoqi", "🌈", "跳棋", "趣味棋类 · 正在规划中", isActive = false),
)

@Composable
fun HomeScreen(
    nickname: String,
    stars: Int,
    onGameClick: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PinkBackground)
    ) {
        // ── 顶部标题 ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(HeaderStart, HeaderEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🌸", fontSize = 48.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "萌萌棋乐园",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "👧 $nickname",
                        fontSize = 16.sp,
                        color = TextLight.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.width(16.dp))
                    StarBar(stars = stars)
                }
            }
        }

        // ── 游戏列表 ──
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            games.forEach { game ->
                GameCard(
                    emoji = game.emoji,
                    title = game.title,
                    subtitle = game.subtitle,
                    badgeText = if (game.isActive) "开始" else "即将上线",
                    isActive = game.isActive,
                    onClick = { onGameClick(game.id) }
                )
            }

            // 底部留白
            Spacer(Modifier.height(16.dp))
        }
    }
}