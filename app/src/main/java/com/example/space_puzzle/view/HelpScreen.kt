package com.example.space_puzzle.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.space_puzzle.ui.theme.*

/**
 * Halaman Bantuan - menjelaskan cara bermain game.
 */
@Composable
fun HelpScreen(onBack: () -> Unit) {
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
                text = "CARA BERMAIN",
                style = MaterialTheme.typography.headlineMedium,
                color = SpaceWhite,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HelpSection(
                icon = "🎯",
                title = "TUJUAN",
                content = "Hubungkan jalur energi dari Roket (Titik Awal) ke Portal dengan memindahkan blok energi. Ketika jalur tersambung, level selesai!"
            )

            HelpSection(
                icon = "🕹",
                title = "KONTROL",
                content = "1. Ketuk blok energi (⚡) untuk memilihnya.\n2. Ketuk sel kosong yang berdekatan untuk memindahkan blok.\n3. Bangun rantai terhubung dari 🚀 ke 🌀."
            )

            HelpSection(
                icon = "🔋",
                title = "JENIS BLOK",
                content = "🚀 Titik Awal - Sumber energi (tetap)\n🌀 Portal - Tujuan energi (tetap)\n⚡ Blok Energi - Blok daya yang bisa dipindah\n🪨 Asteroid - Penghalang yang tidak bisa dipindah\n⬛ Kosong - Ruang terbuka untuk menempatkan blok"
            )

            HelpSection(
                icon = "⭐",
                title = "PENILAIAN",
                content = "• Skor dasar meningkat seiring kesulitan level.\n• Poin bonus untuk sisa waktu.\n• Poin bonus untuk lebih sedikit langkah.\n• Raih hingga 3 bintang per level!"
            )

            HelpSection(
                icon = "💡",
                title = "TIPS",
                content = "• Gunakan tombol PETUNJUK jika kamu bingung.\n• Tombol RESET mengulang level saat ini.\n• Blok yang terhubung bersinar hijau untuk menunjukkan jalur.\n• Rencanakan langkahmu sebelum memindahkan.\n• Perhatikan timer - jangan sampai kehabisan waktu!"
            )

            HelpSection(
                icon = "🌟",
                title = "PENILAIAN BINTANG",
                content = "⭐⭐⭐ - Selesai dengan sedikit langkah & waktu tersisa\n⭐⭐ - Selesai dalam batas langkah par + sedikit waktu\n⭐ - Selesaikan level"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HelpSection(
    icon: String,
    title: String,
    content: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardBackground)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SpaceCyan,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = SpaceWhite.copy(alpha = 0.85f),
            lineHeight = 22.sp
        )
    }
}
