package com.example.space_puzzle.view

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.space_puzzle.model.BlockType
import com.example.space_puzzle.model.GameState
import com.example.space_puzzle.ui.theme.*
import com.example.space_puzzle.viewmodel.GameViewModel

/**
 * Layar game utama dengan grid 5x5, timer, skor, langkah, dan kontrol.
 */
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        GameTopBar(levelName = viewModel.currentLevelName, onBack = onBack)

        Spacer(modifier = Modifier.height(12.dp))

        // Stats Row (Timer, Score, Moves)
        GameStatsRow(
            timeRemaining = viewModel.timeRemaining,
            score = viewModel.liveScore,
            moveCount = viewModel.moveCount,
            maxMoves = viewModel.maxMoves,
            parMoves = viewModel.parMoves,
            formatTime = { viewModel.formatTime(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 5x5 Game Grid
        GameGrid(
            grid = viewModel.grid,
            selectedRow = viewModel.selectedRow,
            selectedCol = viewModel.selectedCol,
            connectedCells = viewModel.connectedCells,
            movableTargets = viewModel.movableTargets,
            hintFrom = viewModel.hintFrom,
            hintTo = viewModel.hintTo,
            onCellTapped = { row, col -> viewModel.onCellTapped(row, col) }
        )

        Spacer(modifier = Modifier.weight(1f))

        // Control Buttons
        GameControls(
            onReset = { viewModel.resetLevel() },
            onHint = { viewModel.showHint() },
            isPlaying = viewModel.gameState == GameState.PLAYING
        )

        Spacer(modifier = Modifier.height(8.dp))
    }

    // Win Dialog
    if (viewModel.gameState == GameState.WON) {
        WinDialog(
            score = viewModel.score,
            stars = viewModel.starsEarned,
            moveCount = viewModel.moveCount,
            timeUsed = (viewModel.currentLevelId.let {
                com.example.space_puzzle.game.LevelDefinitions.getLevel(it)?.timeLimit ?: 120
            }) - viewModel.timeRemaining,
            formatTime = { viewModel.formatTime(it) },
            onNextLevel = {
                val nextLevel = viewModel.currentLevelId + 1
                if (nextLevel <= 10) {
                    viewModel.startLevel(nextLevel)
                }
            },
            onReplay = { viewModel.resetLevel() },
            onMenu = onBack,
            hasNextLevel = viewModel.currentLevelId < 10
        )
    }

    // Lose Dialog
    if (viewModel.gameState == GameState.LOST) {
        LoseDialog(onRetry = { viewModel.resetLevel() }, onMenu = onBack)
    }
}

@Composable
private fun GameTopBar(levelName: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = "Kembali",
                tint = SpaceWhite,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = levelName,
                style = MaterialTheme.typography.headlineSmall,
                color = SpaceWhite,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun GameStatsRow(
    timeRemaining: Int,
    score: Int,
    moveCount: Int,
    maxMoves: Int,
    parMoves: Int,
    formatTime: (Int) -> String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            icon = Icons.Default.Timer,
            label = "WAKTU",
            value = formatTime(timeRemaining),
            color = if (timeRemaining <= 15) SpaceRed else SpaceCyan,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = Icons.Default.Star,
            label = "SKOR",
            value = score.toString(),
            color = SpaceGold,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = Icons.Default.SwapVert,
            label = "LANGKAH",
            value = "$moveCount/$maxMoves",
            subtitle = "Par: $parMoves",
            color = if (moveCount > parMoves + 2) SpaceOrange else SpaceGreen,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            fontSize = 9.sp,
            maxLines = 1
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary.copy(alpha = 0.7f),
                fontSize = 9.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GameGrid(
    grid: List<List<BlockType>>,
    selectedRow: Int,
    selectedCol: Int,
    connectedCells: Set<Pair<Int, Int>>,
    movableTargets: Set<Pair<Int, Int>>,
    hintFrom: Pair<Int, Int>?,
    hintTo: Pair<Int, Int>?,
    onCellTapped: (Int, Int) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "grid")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "pulse"
    )
    val hintPulse by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "hint_pulse"
    )
    val targetPulse by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "target_pulse"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, SpacePurple.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(SpaceMedium.copy(alpha = 0.5f), SpaceDeepDark.copy(alpha = 0.9f))
                )
            )
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            grid.forEachIndexed { row, rowList ->
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowList.forEachIndexed { col, blockType ->
                        val isSelected = row == selectedRow && col == selectedCol
                        val isConnected = Pair(row, col) in connectedCells
                        val isHintFrom = hintFrom == Pair(row, col)
                        val isHintTo = hintTo == Pair(row, col)
                        val isMovableTarget = Pair(row, col) in movableTargets

                        GridCell(
                            blockType = blockType,
                            isSelected = isSelected,
                            isConnected = isConnected,
                            isHintFrom = isHintFrom,
                            isHintTo = isHintTo,
                            isMovableTarget = isMovableTarget,
                            pulseAlpha = pulseAlpha,
                            hintPulse = hintPulse,
                            targetPulse = targetPulse,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { onCellTapped(row, col) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GridCell(
    blockType: BlockType,
    isSelected: Boolean,
    isConnected: Boolean,
    isHintFrom: Boolean,
    isHintTo: Boolean,
    isMovableTarget: Boolean,
    pulseAlpha: Float,
    hintPulse: Float,
    targetPulse: Float,
    modifier: Modifier = Modifier
) {
    val cellColor = when (blockType) {
        BlockType.EMPTY -> Color(0xFF1A1A3E).copy(alpha = 0.3f)
        BlockType.ENERGY -> EnergyBlockColor
        BlockType.START -> StartBlockColor
        BlockType.PORTAL -> PortalBlockColor
        BlockType.OBSTACLE -> ObstacleBlockColor
    }

    val icon = when (blockType) {
        BlockType.EMPTY -> ""
        BlockType.ENERGY -> "⚡"
        BlockType.START -> "🚀"
        BlockType.PORTAL -> "🌀"
        BlockType.OBSTACLE -> "🪨"
    }

    val bgModifier = when {
        isMovableTarget -> Modifier.background(
            SpaceCyan.copy(alpha = 0.15f),
            RoundedCornerShape(10.dp)
        )
        blockType == BlockType.EMPTY -> Modifier.background(cellColor, RoundedCornerShape(10.dp))
        else -> Modifier.background(
            brush = Brush.linearGradient(
                colors = listOf(cellColor, cellColor.copy(alpha = 0.7f))
            ),
            shape = RoundedCornerShape(10.dp)
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .then(bgModifier),
        contentAlignment = Alignment.Center
    ) {
        // Selection glow
        if (isSelected) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = SelectedGlow.copy(alpha = pulseAlpha),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }

        // Connected path glow
        if (isConnected && !isSelected && blockType != BlockType.EMPTY) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = ConnectedGlow.copy(alpha = pulseAlpha * 0.5f),
                    cornerRadius = CornerRadius(10.dp.toPx())
                )
            }
        }

        // Movable target indicator (dashed border + dot)
        if (isMovableTarget && !isSelected) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = SpaceCyan.copy(alpha = targetPulse * 0.7f),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
                // Center dot indicator
                drawCircle(
                    color = SpaceCyan.copy(alpha = targetPulse),
                    radius = size.minDimension * 0.1f,
                    center = Offset(size.width / 2, size.height / 2)
                )
            }
        }

        // Hint highlighting
        if (isHintFrom || isHintTo) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = HintGlow.copy(alpha = hintPulse),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = if (isHintTo) Stroke(width = 2.dp.toPx()) else Stroke(width = 3.dp.toPx())
                )
            }
        }

        // Block icon
        if (icon.isNotEmpty()) {
            Text(
                text = icon,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun GameControls(
    onReset: () -> Unit,
    onHint: () -> Unit,
    isPlaying: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onReset,
            enabled = isPlaying,
            colors = ButtonDefaults.buttonColors(
                containerColor = SpaceOrange.copy(alpha = 0.85f),
                disabledContainerColor = SpaceOrange.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(48.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("ULANGI", style = MaterialTheme.typography.labelLarge, letterSpacing = 1.sp)
        }

        Button(
            onClick = onHint,
            enabled = isPlaying,
            colors = ButtonDefaults.buttonColors(
                containerColor = SpaceCyan.copy(alpha = 0.85f),
                disabledContainerColor = SpaceCyan.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(48.dp)
        ) {
            Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("PETUNJUK", style = MaterialTheme.typography.labelLarge, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun WinDialog(
    score: Int,
    stars: Int,
    moveCount: Int,
    timeUsed: Int,
    formatTime: (Int) -> String,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onMenu: () -> Unit,
    hasNextLevel: Boolean
) {
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SpaceDark),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "LEVEL SELESAI!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SpaceGreen,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Stars with glow effect
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { i ->
                        Text(
                            text = if (i < stars) "⭐" else "☆",
                            fontSize = 40.sp,
                            color = if (i < stars) SpaceGold else TextSecondary.copy(alpha = 0.3f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Stats in a card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SpaceDeepDark.copy(alpha = 0.5f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Skor: $score",
                        color = SpaceGold,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Langkah", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                            Text("$moveCount", color = SpaceWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Waktu", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                            Text(formatTime(timeUsed), color = SpaceCyan, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Buttons
                if (hasNextLevel) {
                    Button(
                        onClick = onNextLevel,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SpaceGreen,
                            contentColor = SpaceDeepDark
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("LEVEL BERIKUTNYA", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onReplay,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SpaceOrange)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ULANGI", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onMenu,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SpaceWhite)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("MENU", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LoseDialog(
    onRetry: () -> Unit,
    onMenu: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SpaceDark),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("💫", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "WAKTU HABIS!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SpaceRed,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Jangan menyerah, astronot!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SpaceOrange,
                        contentColor = SpaceWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("COBA LAGI", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onMenu,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SpaceWhite)
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("MENU", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
