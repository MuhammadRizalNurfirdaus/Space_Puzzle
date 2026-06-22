package com.example.space_puzzle.view

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.space_puzzle.ui.theme.*

/**
 * Halaman Tentang - menampilkan info game dan kredit pengembang.
 */
@Composable
fun AboutScreen(onBack: () -> Unit) {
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
                text = "TENTANG",
                style = MaterialTheme.typography.headlineMedium,
                color = SpaceWhite,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        // Scrollable content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Planet icon
            Canvas(modifier = Modifier.size(120.dp)) {
                val cx = size.width / 2
                val cy = size.height / 2

                // Glow
                drawCircle(
                    color = SpacePurple.copy(alpha = 0.2f),
                    radius = size.width * 0.48f,
                    center = Offset(cx, cy)
                )

                // Planet body
                drawCircle(
                    color = SpacePurple,
                    radius = size.width * 0.32f,
                    center = Offset(cx, cy)
                )

                // Ring
                drawOval(
                    color = SpaceCyan.copy(alpha = 0.6f),
                    topLeft = Offset(cx - size.width * 0.45f, cy - size.height * 0.06f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.9f, size.height * 0.12f)
                )

                // Surface details
                drawCircle(
                    color = SpaceNebula.copy(alpha = 0.4f),
                    radius = size.width * 0.08f,
                    center = Offset(cx - size.width * 0.1f, cy - size.height * 0.08f)
                )
                drawCircle(
                    color = SpaceNebula.copy(alpha = 0.3f),
                    radius = size.width * 0.05f,
                    center = Offset(cx + size.width * 0.12f, cy + size.height * 0.06f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Game title
            Text(
                text = "SPACE PUZZLE EXPLORER",
                style = MaterialTheme.typography.displaySmall,
                color = SpaceWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                letterSpacing = 2.sp
            )

            Text(
                text = "Versi 1.0.0",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Description card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBackground)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DESKRIPSI",
                    style = MaterialTheme.typography.titleMedium,
                    color = SpaceCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Space Puzzle Explorer adalah game puzzle menantang yang berlatar di luar angkasa yang luas. Pindahkan blok energi melalui ruang angkasa untuk menghubungkan landasan roket ke portal dimensi. Dengan 10 level yang semakin sulit, uji kemampuan pemecahan masalahmu saat menjelajahi ladang asteroid, nebula, dan zona materi gelap.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SpaceWhite.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Developer card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBackground)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PENGEMBANG",
                    style = MaterialTheme.typography.titleMedium,
                    color = SpaceGold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Space Puzzle Team",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SpaceWhite,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Proyek Pengembangan Game Android",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Dibangun dengan Kotlin & Jetpack Compose",
                    style = MaterialTheme.typography.bodySmall,
                    color = SpacePurple
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Game features
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBackground)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "FITUR",
                    style = MaterialTheme.typography.titleMedium,
                    color = SpaceGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                val features = listOf(
                    "🎮 10 level yang menantang",
                    "🧩 Algoritma pathfinding BFS",
                    "⭐ Sistem penilaian bintang",
                    "💾 Penyimpanan progres otomatis",
                    "🎵 Efek suara & musik latar",
                    "🌌 Visual bertema luar angkasa"
                )
                features.forEach { feature ->
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpaceWhite.copy(alpha = 0.85f),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Teknologi card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBackground)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TEKNOLOGI",
                    style = MaterialTheme.typography.titleMedium,
                    color = SpaceOrange,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                val techs = listOf(
                    "🟣 Kotlin - Bahasa pemrograman utama",
                    "🎨 Jetpack Compose - UI modern",
                    "📐 Material Design 3 - Desain antarmuka",
                    "🏗️ MVVM - Arsitektur aplikasi",
                    "💾 SharedPreferences - Penyimpanan data",
                    "🔊 ToneGenerator - Efek suara"
                )
                techs.forEach { tech ->
                    Text(
                        text = tech,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpaceWhite.copy(alpha = 0.85f),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "© 2026 Space Puzzle Team. Hak cipta dilindungi.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
