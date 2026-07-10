package com.gamecollection.ui.gomoku

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamecollection.ui.theme.*

/** 模式选择页：人机挑战 / 双人对战 */
@Composable
fun ModeSelectScreen(
    onPve: () -> Unit,
    onPvp: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PinkBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))

        // 标题
        Text("🌸 五子棋", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(Modifier.height(8.dp))
        Text("请选择玩法", fontSize = 16.sp, color = TextMuted)
        Spacer(Modifier.height(40.dp))

        // AI 对战
        ModeCard(
            emoji = "🤖",
            title = "人机挑战",
            subtitle = "和AI下一盘棋",
            onClick = onPve
        )
        Spacer(Modifier.height(16.dp))

        // 双人
        ModeCard(
            emoji = "👧👧",
            title = "双人对战",
            subtitle = "两个人一起玩",
            onClick = onPvp
        )

        Spacer(Modifier.weight(1f))

        TextButton(onClick = onBack) {
            Text("← 返回首页", fontSize = 16.sp, color = TextMuted)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ModeCard(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardActiveBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 40.sp)
            Spacer(Modifier.width(20.dp))
            Column {
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, fontSize = 14.sp, color = TextMuted)
            }
        }
    }
}