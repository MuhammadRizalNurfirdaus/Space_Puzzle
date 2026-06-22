package com.example.space_puzzle.view

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.space_puzzle.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Splash screen displayed for 2 seconds before navigating to main menu.
 */
@Composable
fun SplashScreen(onNavigateToMenu: () -> Unit) {
    // Navigate after 2 seconds
    LaunchedEffect(Unit) {
        delay(2000)
        onNavigateToMenu()
    }

    // Fade in animation
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val alphaAnim by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "splash_fade"
    )

    val scaleAnim by animateFloatAsState(
        targetValue = if (started) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splash_scale"
    )

    // Pulsing glow
    val infiniteTransition = rememberInfiniteTransition(label = "splash_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .alpha(alphaAnim)
                .scale(scaleAnim)
        ) {
            // Planet/Astronaut icon drawn with Canvas
            Canvas(
                modifier = Modifier.size(120.dp)
            ) {
                val centerX = size.width / 2
                val centerY = size.height / 2

                // Outer glow
                drawCircle(
                    color = SpacePurple.copy(alpha = glowAlpha * 0.3f),
                    radius = size.width * 0.48f,
                    center = Offset(centerX, centerY)
                )

                // Planet
                drawCircle(
                    color = SpacePurple,
                    radius = size.width * 0.3f,
                    center = Offset(centerX, centerY)
                )

                // Planet ring
                drawOval(
                    color = SpaceCyan.copy(alpha = 0.7f),
                    topLeft = Offset(centerX - size.width * 0.42f, centerY - size.height * 0.08f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.84f, size.height * 0.16f)
                )

                // Stars around planet
                drawCircle(
                    color = SpaceGold,
                    radius = 3f,
                    center = Offset(centerX - size.width * 0.4f, centerY - size.height * 0.35f)
                )
                drawCircle(
                    color = SpaceWhite,
                    radius = 2f,
                    center = Offset(centerX + size.width * 0.38f, centerY - size.height * 0.3f)
                )
                drawCircle(
                    color = SpaceCyan,
                    radius = 2.5f,
                    center = Offset(centerX + size.width * 0.35f, centerY + size.height * 0.35f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title
            Text(
                text = "SPACE PUZZLE",
                fontSize = 32.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                color = SpaceWhite,
                textAlign = TextAlign.Center,
                letterSpacing = 4.sp
            )

            Text(
                text = "EXPLORER",
                fontSize = 24.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                color = SpaceCyan,
                textAlign = TextAlign.Center,
                letterSpacing = 8.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Loading dots
            LoadingDots()
        }
    }
}

@Composable
private fun LoadingDots() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val dot1 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "dot1"
    )
    val dot2 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, 200), RepeatMode.Reverse),
        label = "dot2"
    )
    val dot3 by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, 400), RepeatMode.Reverse),
        label = "dot3"
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("●", color = SpacePurple.copy(alpha = dot1), fontSize = 20.sp)
        Text("●", color = SpacePurple.copy(alpha = dot2), fontSize = 20.sp)
        Text("●", color = SpacePurple.copy(alpha = dot3), fontSize = 20.sp)
    }
}
