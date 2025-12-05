package com.example.projectpab.ui.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectpab.R

@Composable
fun WelcomeScreen(onGetStartedClick: () -> Unit = {}) {
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)
    val bgLight = Color(0xFFF3F4F6) // Warna background abu-abu sangat muda

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(bgLight)
    ) {
        // --- Bagian Atas (Header Gradient) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp) // Tinggi header
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)) // Lengkungan bawah
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(purpleStart, blueEnd)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 48.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Icon Bulan Kecil di Header
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.icon_bulan),
                        contentDescription = "Moon Icon",
                        modifier = Modifier.size(40.dp), // Ukuran icon kecil
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Welcome to\nMindSleep",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 36.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Track your sleep, understand your mood,\nand improve your well-being.",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        }

        // --- Bagian Konten (Cards) ---
        Column(
            modifier = Modifier
                .padding(24.dp)
        ) {
            // Card 1: Sleep Tracking
            FeatureCard(
                iconRes = R.drawable.icon_kasur,
                title = "Sleep Tracking",
                subtitle = "Monitor your sleep patterns",
                iconBgColor = Color(0xFFA855F7) // Ungu
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            // Card 2: Mood Tracking
            FeatureCard(
                iconRes = R.drawable.icon_love,
                title = "Mood Tracking",
                subtitle = "Understand your emotions",
                iconBgColor = Color(0xFF3B82F6) // Biru
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Card 3: Weekly Insights
            FeatureCard(
                iconRes = R.drawable.icon_analis,
                title = "Weekly Insights",
                subtitle = "Get personalized reports",
                iconBgColor = Color(0xFF6366F1) // Indigo
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Tombol Get Started
            Button(
                onClick = onGetStartedClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(28.dp), spotColor = blueEnd),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues() // Hilangkan padding default
            ) {
                // Gradient Button
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(colors = listOf(purpleStart, blueEnd)),
                            shape = RoundedCornerShape(28.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Get Started",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// Komponen Card yang bisa dipakai ulang
@Composable
fun FeatureCard(iconRes: Int, title: String, subtitle: String, iconBgColor: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth().height(80.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kotak Icon Warna-warni
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(iconBgColor, iconBgColor.copy(alpha = 0.7f))
                        )
                    )
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WelcomeScreenPreview() {
    WelcomeScreen()
}
