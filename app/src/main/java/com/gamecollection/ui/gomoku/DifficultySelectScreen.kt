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
import com.gamecollection.domain.model.Difficulty
import com.gamecollection.ui.theme.*

/** 难度选择页 */
@Composable
fun DifficultySelectScreen(
    onSelect: (Difficulty) -> Unit,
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

        Text("选择AI难度", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(Modifier.height(36.dp))

        Difficulty.entries.forEach { diff ->
            DifficultyCard(difficulty = diff, onClick = { onSelect(diff) })
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.weight(1f))
        TextButton(onClick = onBack) {
            Text("← 返回", fontSize = 16.sp, color = TextMuted)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun DifficultyCard(difficulty: Difficulty, onClick: () -> Unit) {
    val color = when (difficulty) {
        Difficulty.EASY -> PinkPrimaryContainer
        Difficulty.NORMAL -> PinkSecondaryContainer
        Difficulty.HARD -> PinkTertiary
    }
    val textColor = when (difficulty) {
        Difficulty.EASY -> PinkOnPrimaryContainer
        Difficulty.NORMAL -> PinkOnSecondaryContainer
        Difficulty.HARD -> PinkOnTertiary
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .shadow(3.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${difficulty.emoji}  ${difficulty.label}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}