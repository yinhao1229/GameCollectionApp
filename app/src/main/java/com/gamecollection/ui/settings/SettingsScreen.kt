package com.gamecollection.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamecollection.domain.model.ChessTheme
import com.gamecollection.ui.theme.*

@Composable
fun SettingsScreen(
    nickname: String,
    soundEnabled: Boolean,
    animationEnabled: Boolean,
    currentTheme: ChessTheme,
    onNicknameChange: (String) -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onAnimationToggle: (Boolean) -> Unit,
    onThemeChange: (ChessTheme) -> Unit,
    onBack: () -> Unit
) {
    var editNickname by remember { mutableStateOf(false) }
    var tempNickname by remember { mutableStateOf(nickname) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PinkBackground)
    ) {
        // 标题栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(PinkPrimary)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("← 返回", fontSize = 16.sp, color = TextLight)
            }
            Spacer(Modifier.weight(1f))
            Text(
                "设置",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(64.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ── 昵称 ──
            SettingsCard(title = "昵称") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (editNickname) "👧" else "👧  $nickname",
                        fontSize = 18.sp,
                        color = TextDark
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { editNickname = !editNickname }) {
                        Text(if (editNickname) "取消" else "修改", color = PinkPrimary)
                    }
                }
                if (editNickname) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tempNickname,
                        onValueChange = {
                            if (it.length <= 12) tempNickname = it
                        },
                        label = { Text("新昵称") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (tempNickname.isNotBlank()) {
                                    onNicknameChange(tempNickname)
                                    editNickname = false
                                }
                            }
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (tempNickname.isNotBlank()) {
                                onNicknameChange(tempNickname)
                                editNickname = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                    ) {
                        Text("保存")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── 开关设置 ──
            SettingsCard(title = "游戏设置") {
                SettingsSwitch(
                    label = "🔊 音效",
                    checked = soundEnabled,
                    onCheckedChange = onSoundToggle
                )
                Divider(modifier = Modifier.padding(vertical = 4.dp))
                SettingsSwitch(
                    label = "✨ 动画",
                    checked = animationEnabled,
                    onCheckedChange = onAnimationToggle
                )
            }

            Spacer(Modifier.height(12.dp))

            // ── 棋子主题 ──
            SettingsCard(title = "棋子主题") {
                ChessTheme.entries.forEach { theme ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onThemeChange(theme) }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${theme.blackEmoji} vs ${theme.whiteEmoji}",
                            fontSize = 20.sp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            theme.label,
                            fontSize = 16.sp,
                            color = if (theme == currentTheme) PinkPrimary else TextDark,
                            fontWeight = if (theme == currentTheme) FontWeight.Bold else FontWeight.Normal
                        )
                        if (theme == currentTheme) {
                            Spacer(Modifier.weight(1f))
                            Text("✓", color = PinkPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (theme != ChessTheme.entries.last()) {
                        Divider()
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── 关于 ──
            SettingsCard(title = "关于") {
                Text("🌸 萌萌棋乐园 v1.0", fontSize = 14.sp, color = TextMuted)
                Spacer(Modifier.height(4.dp))
                Text("专为小朋友设计的棋类游戏平台", fontSize = 13.sp, color = TextMuted)
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardActiveBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun SettingsSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 16.sp, color = TextDark)
        Spacer(Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = PinkPrimary,
                checkedThumbColor = TextLight
            )
        )
    }
}