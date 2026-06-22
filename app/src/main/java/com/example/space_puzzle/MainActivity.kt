package com.example.space_puzzle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.space_puzzle.ui.theme.*
import com.example.space_puzzle.view.*
import com.example.space_puzzle.viewmodel.GameViewModel

/**
 * Main Activity - Single activity architecture with Compose Navigation.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Space_PuzzleTheme {
                val navController = rememberNavController()
                val gameViewModel: GameViewModel = viewModel()

                Box(modifier = Modifier.fillMaxSize()) {
                    // Animated space background
                    SpaceBackground()

                    // Navigation
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onNavigateToMenu = {
                                    navController.navigate("main_menu") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("main_menu") {
                            MainMenuScreen(
                                onPlay = { navController.navigate("level_select") },
                                onHelp = { navController.navigate("help") },
                                onAbout = { navController.navigate("about") },
                                onExit = { finish() },
                                totalScore = gameViewModel.getTotalScore()
                            )
                        }

                        composable("level_select") {
                            LevelSelectScreen(
                                levelProgress = gameViewModel.levelProgressList,
                                onLevelSelected = { levelId ->
                                    gameViewModel.startLevel(levelId)
                                    navController.navigate("game")
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("game") {
                            GameScreen(
                                viewModel = gameViewModel,
                                onBack = {
                                    gameViewModel.audioManager.stopBackgroundMusic()
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("help") {
                            HelpScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("about") {
                            AboutScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Animated space background with twinkling stars and nebula effect.
 */
@Composable
fun SpaceBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "space_bg")

    // Star twinkling animation
    val starAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_alpha"
    )

    val starAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_alpha2"
    )

    // Remember star positions
    val stars = remember {
        List(80) {
            Triple(
                (0..1000).random() / 1000f,
                (0..1000).random() / 1000f,
                (1..3).random()
            )
        }
    }

    val stars2 = remember {
        List(40) {
            Triple(
                (0..1000).random() / 1000f,
                (0..1000).random() / 1000f,
                (1..2).random()
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Gradient background
        drawRect(
            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                colors = listOf(
                    SpaceDeepDark,
                    SpaceDark,
                    SpaceMedium,
                    SpaceDark,
                    SpaceDeepDark
                )
            ),
            size = size
        )

        // Nebula glow
        drawCircle(
            color = SpaceNebula.copy(alpha = 0.15f),
            radius = size.width * 0.4f,
            center = Offset(size.width * 0.3f, size.height * 0.3f)
        )
        drawCircle(
            color = SpacePurple.copy(alpha = 0.08f),
            radius = size.width * 0.3f,
            center = Offset(size.width * 0.7f, size.height * 0.6f)
        )
        drawCircle(
            color = SpacePink.copy(alpha = 0.05f),
            radius = size.width * 0.25f,
            center = Offset(size.width * 0.5f, size.height * 0.8f)
        )

        // Stars layer 1
        stars.forEach { (x, y, r) ->
            drawCircle(
                color = SpaceWhite.copy(alpha = starAlpha * (0.5f + r * 0.15f)),
                radius = r.toFloat(),
                center = Offset(x * size.width, y * size.height)
            )
        }

        // Stars layer 2 (different twinkle)
        stars2.forEach { (x, y, r) ->
            drawCircle(
                color = Color(0xFFCCCCFF).copy(alpha = starAlpha2 * 0.6f),
                radius = r.toFloat() * 0.8f,
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}
