package com.example.space_puzzle.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.space_puzzle.model.LevelProgress
import com.example.space_puzzle.ui.theme.*

/**
 * Level selection screen showing all 10 levels with progress.
 */
@Composable
fun LevelSelectScreen(
    levelProgress: List<LevelProgress>,
    onLevelSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = SpaceWhite,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "PILIH LEVEL",
                style = MaterialTheme.typography.headlineMedium,
                color = SpaceWhite,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Level grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(levelProgress) { progress ->
                LevelCard(
                    progress = progress,
                    onClick = {
                        if (progress.isUnlocked) {
                            onLevelSelected(progress.levelId)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LevelCard(
    progress: LevelProgress,
    onClick: () -> Unit
) {
    val backgroundColor = if (progress.isUnlocked) {
        Brush.linearGradient(
            colors = listOf(SpaceNebula.copy(alpha = 0.6f), SpaceMedium.copy(alpha = 0.4f))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFF1A1A2E).copy(alpha = 0.6f), Color(0xFF1A1A2E).copy(alpha = 0.4f))
        )
    }

    val borderColor = when {
        !progress.isUnlocked -> TextSecondary.copy(alpha = 0.3f)
        progress.stars >= 3 -> SpaceGold
        progress.stars >= 1 -> SpaceGreen
        else -> SpacePurple.copy(alpha = 0.5f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.2f)
            .clickable(enabled = progress.isUnlocked, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(backgroundColor)
        ) {
            // Border effect
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Transparent)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (progress.isUnlocked) {
                    // Level number
                    Text(
                        text = "LEVEL",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "${progress.levelId}",
                        style = MaterialTheme.typography.displaySmall,
                        color = SpaceWhite,
                        fontWeight = FontWeight.Bold
                    )

                    // Stars
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        repeat(3) { i ->
                            Text(
                                text = if (i < progress.stars) "⭐" else "☆",
                                fontSize = 14.sp,
                                color = if (i < progress.stars) SpaceGold else TextSecondary.copy(alpha = 0.4f)
                            )
                        }
                    }

                    // Best score
                    if (progress.bestScore > 0) {
                        Text(
                            text = "Terbaik: ${progress.bestScore}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SpaceGold.copy(alpha = 0.8f),
                            fontSize = 10.sp
                        )
                    }
                } else {
                    // Locked
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Terkunci",
                        tint = TextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "LEVEL ${progress.levelId}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "TERKUNCI",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary.copy(alpha = 0.4f),
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
