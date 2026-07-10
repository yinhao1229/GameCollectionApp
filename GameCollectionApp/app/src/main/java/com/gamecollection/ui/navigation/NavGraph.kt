package com.gamecollection.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gamecollection.data.db.AppDatabase
import com.gamecollection.data.repository.GameRepository
import com.gamecollection.domain.model.Difficulty
import com.gamecollection.domain.model.GameMode
import com.gamecollection.ui.gomoku.*
import com.gamecollection.ui.home.HomeScreen
import com.gamecollection.ui.home.HomeViewModel
import com.gamecollection.ui.settings.SettingsScreen
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }
    val repository = remember { GameRepository(db) }
    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
    val gomokuViewModel: GomokuViewModel = viewModel(factory = GomokuViewModel.Factory(repository))

    val user by homeViewModel.user.collectAsState()
    val nickname = user?.nickname ?: "小朋友"
    val stars = user?.stars ?: 0
    val soundEnabled = user?.soundEnabled ?: true
    val animationEnabled = user?.animationEnabled ?: true
    val themeName = user?.chessTheme ?: "PANDA_RABBIT"

    NavHost(navController = navController, startDestination = Routes.HOME) {

        // ── 首页 ──
        composable(Routes.HOME) {
            HomeScreen(
                nickname = nickname,
                stars = stars,
                onGameClick = { gameId ->
                    when (gameId) {
                        "gomoku" -> navController.navigate(Routes.GOMOKU_MODE_SELECT)
                    }
                },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) }
            )
        }

        // ── 五子棋模式选择 ──
        composable(Routes.GOMOKU_MODE_SELECT) {
            ModeSelectScreen(
                onPve = { navController.navigate(Routes.GOMOKU_DIFFICULTY) },
                onPvp = {
                    gomokuViewModel.setMode(GameMode.PVP)
                    gomokuViewModel.startGame()
                    navController.navigate(Routes.gameRoute("pvp"))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // ── 难度选择 ──
        composable(Routes.GOMOKU_DIFFICULTY) {
            DifficultySelectScreen(
                onSelect = { difficulty ->
                    gomokuViewModel.setMode(GameMode.PVE)
                    gomokuViewModel.setDifficulty(difficulty)
                    navController.navigate(Routes.gameRoute("pve", difficulty.name.lowercase()))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // ── 游戏界面 ──
        composable(
            route = Routes.GOMOKU_GAME,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType; defaultValue = "normal" }
            )
        ) { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "pve"
            val diff = backStackEntry.arguments?.getString("difficulty") ?: "normal"
            val gameMode = if (mode == "pvp") GameMode.PVP else GameMode.PVE
            val difficulty = try { Difficulty.valueOf(diff.uppercase()) } catch (_: Exception) { Difficulty.NORMAL }

            GameScreen(
                engine = gomokuViewModel.engine,
                mode = gameMode,
                difficulty = if (gameMode == GameMode.PVE) difficulty else null,
                onGameEnd = { result, steps ->
                    // 异步保存记录
                    kotlinx.coroutines.MainScope().launch {
                        gomokuViewModel.onGameEnd(result, steps)
                    }
                },
                onBack = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        // ── 设置 ──
        composable(Routes.SETTINGS) {
            val currentTheme = try {
                com.gamecollection.domain.model.ChessTheme.valueOf(themeName)
            } catch (_: Exception) {
                com.gamecollection.domain.model.ChessTheme.PANDA_RABBIT
            }

            SettingsScreen(
                nickname = nickname,
                soundEnabled = soundEnabled,
                animationEnabled = animationEnabled,
                currentTheme = currentTheme,
                onNicknameChange = { repository.updateNickname(it) },
                onSoundToggle = { repository.updateSound(it) },
                onAnimationToggle = { repository.updateAnimation(it) },
                onThemeChange = { repository.updateChessTheme(it.name) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

// 需要导入
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch