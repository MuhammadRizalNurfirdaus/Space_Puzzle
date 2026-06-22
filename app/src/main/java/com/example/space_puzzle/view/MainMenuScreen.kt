package com.example.space_puzzle.view

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.space_puzzle.ui.theme.*

/**
 * Main menu screen with Play, Level, Help, About, Exit buttons.
 */
@Composable
fun MainMenuScreen(
    onPlay: () -> Unit,
    onHelp: () -> Unit,
    onAbout: () -> Unit,
    onExit: () -> Unit,
    totalScore: Int
) {
    var showExitDialog by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "menu_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "title_glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 48.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Title Section
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Astronaut icon
                Canvas(modifier = Modifier.size(80.dp)) {
                    val cx = size.width / 2
                    val cy = size.height / 2
                    // Helmet
                    drawCircle(color = SpaceWhite.copy(alpha = 0.9f), radius = size.width * 0.28f, center = Offset(cx, cy - size.height * 0.05f))
                    // Visor
                    drawCircle(color = SpaceCyan.copy(alpha = 0.7f), radius = size.width * 0.2f, center = Offset(cx, cy - size.height * 0.05f))
                    // Body
                    drawRoundRect(
                        color = SpaceWhite.copy(alpha = 0.8f),
                        topLeft = Offset(cx - size.width * 0.18f, cy + size.height * 0.18f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.36f, size.height * 0.25f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "SPACE PUZZLE",
                    style = MaterialTheme.typography.displayMedium,
                    color = SpaceWhite.copy(alpha = glowAlpha),
                    textAlign = TextAlign.Center,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "EXPLORER",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SpaceCyan,
                    textAlign = TextAlign.Center,
                    letterSpacing = 6.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (totalScore > 0) {
                    Text(
                        text = "⭐ Total Skor: $totalScore",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpaceGold
                    )
                }
            }

            // Menu Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SpaceMenuButton(
                    text = "MAIN",
                    icon = Icons.Default.PlayArrow,
                    color = SpaceGreen,
                    onClick = onPlay
                )

                SpaceMenuButton(
                    text = "LEVEL",
                    icon = Icons.Default.Star,
                    color = SpaceCyan,
                    onClick = onPlay
                )

                SpaceMenuButton(
                    text = "BANTUAN",
                    icon = Icons.Default.Info,
                    color = SpacePurple,
                    onClick = onHelp
                )

                SpaceMenuButton(
                    text = "TENTANG",
                    icon = Icons.Default.Person,
                    color = SpaceOrange,
                    onClick = onAbout
                )

                SpaceMenuButton(
                    text = "KELUAR",
                    icon = Icons.Default.Close,
                    color = SpaceRed,
                    onClick = { showExitDialog = true }
                )
            }

            // Footer
            Text(
                text = "v1.0 • Space Puzzle Explorer",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }

    // Exit Confirmation Dialog
    if (showExitDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showExitDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🚀", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "KELUAR?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SpaceWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Apakah kamu yakin ingin keluar dari permainan?",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showExitDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SpaceWhite)
                        ) {
                            Text("TIDAK")
                        }
                        Button(
                            onClick = onExit,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SpaceRed)
                        ) {
                            Text("YA, KELUAR")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpaceMenuButton(
    text: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.15f),
                        color.copy(alpha = 0.25f),
                        color.copy(alpha = 0.15f)
                    )
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = color),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = SpaceWhite,
                letterSpacing = 2.sp
            )
        }

        // Border
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 1.dp,
                    color = color.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                )
        )
    }
}
