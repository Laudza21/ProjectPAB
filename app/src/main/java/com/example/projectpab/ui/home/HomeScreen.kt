package com.example.projectpab.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectpab.R
import com.example.projectpab.data.MindSleepRepository
import com.example.projectpab.data.SleepRecordEntity
import com.example.projectpab.data.MoodRecordEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    onAddSleepClick: () -> Unit = {},
    onAddMoodClick: () -> Unit = {},
    onStatsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val bgLight = Color(0xFFF3F4F6)
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)
    
    // Get repository and observe data
    val context = LocalContext.current
    val repository = remember { MindSleepRepository.getInstance(context) }
    val userId = repository.getCurrentUserId() ?: 0L
    
    // Calculate time range - tanpa remember agar selalu terupdate
    val endOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
    }.timeInMillis
    
    val startOf7Days = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -6)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }.timeInMillis
    
    // Observe data with Flow - akan auto-update saat data berubah
    val lastSleep by repository.observeLastSleep(userId).collectAsState(initial = null)
    
    var showMenuDropdown by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                onHomeClick = { /* already on home */ },
                onStatsClick = onStatsClick,
                onHistoryClick = onHistoryClick,
                onProfileClick = onProfileClick
            )
        },
        containerColor = bgLight
    ) { paddingValues ->

        // Kita gunakan BOX sebagai root agar bisa menumpuk (Layering)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Padding agar konten tidak tertutup Bottom Nav
        ) {
            // --- LAYER 1: HEADER BACKGROUND (DI BELAKANG) ---
            // Header ini diam di posisi atas
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp) // Tinggi background ungu
                        .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                        .background(
                            brush = Brush.verticalGradient(colors = listOf(purpleStart, blueEnd))
                        )
                )
                // Sisa area bawah kosong (background abu otomatis dari container)
            }

            // --- LAYER 2: KONTEN SCROLLABLE (DI DEPAN) ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // 1. Header Text & Notification
                // Posisinya di atas background ungu
                DashboardHeaderContent()

                // Spacer transparan untuk memberi jarak sebelum kartu dimulai
                Spacer(modifier = Modifier.height(20.dp))

                // Container untuk Kartu-kartu
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 20.dp) // Padding bawah tambahan agar tidak mentok
                ) {
                    // 2. Sleep Score Card
                    SleepScoreCard(score = lastSleep?.sleepScore ?: 0)

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Last Night Sleep
                    LastNightSleepCard(sleepRecord = lastSleep)

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. Today's Mood (dari sleep record)
                    MoodCardFromSleep(sleepRecord = lastSleep)

                    Spacer(modifier = Modifier.height(24.dp))

                    // 5. Quick Action Buttons
                    QuickActionButtons(
                        onAddSleepClick = onAddSleepClick,
                        onAddMoodClick = onAddMoodClick
                    )
                }
            }
        }
    }
}

// --- KOMPONEN HEADER CONTENT (Text & Icon) ---
@Composable
fun DashboardHeaderContent() {
    var showMenu by remember { mutableStateOf(false) }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Menggunakan statusBarsPadding agar tidak ketutup notch/status bar HP
            .statusBarsPadding()
            .padding(top = 24.dp, start = 24.dp, end = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Good Evening",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
            Text(
                text = "Hi, welcome back",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Menu Titik Tiga
        Box {
            IconButton(onClick = { showMenu = true }) {
                Icon(
                    painter = painterResource(id = R.drawable.icon_notifikasi),
                    contentDescription = "Menu",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("🔔 Notifications") },
                    onClick = { 
                        showMenu = false
                        // TODO: Navigate to notifications
                    }
                )
                DropdownMenuItem(
                    text = { Text("🤖 AI Assistant") },
                    onClick = { 
                        showMenu = false
                        // TODO: Navigate to AI
                    }
                )
                DropdownMenuItem(
                    text = { Text("⚙️ Settings") },
                    onClick = { 
                        showMenu = false
                        // TODO: Navigate to settings
                    }
                )
            }
        }
    }
}

// --- KOMPONEN KARTU ---

@Composable
fun SleepScoreCard(score: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sleep Score",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Icon(
                    painter = painterResource(id = R.drawable.icon_bulan),
                    contentDescription = null,
                    tint = Color(0xFFA855F7),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = score.toString(),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFA855F7)
                )
                Text(
                    text = " /100",
                    fontSize = 18.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Great sleep quality!",
                color = Color(0xFF10B981),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun LastNightSleepCard(sleepRecord: SleepRecordEntity?) {
    val duration: String
    val timeRange: String
    val quality: String
    
    if (sleepRecord != null) {
        val durationMillis = sleepRecord.endTimeMillis - sleepRecord.startTimeMillis
        val hours = durationMillis / (1000 * 60 * 60)
        val minutes = (durationMillis % (1000 * 60 * 60)) / (1000 * 60)
        duration = "${hours}h ${minutes}m"
        
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val startTime = timeFormat.format(Date(sleepRecord.startTimeMillis))
        val endTime = timeFormat.format(Date(sleepRecord.endTimeMillis))
        timeRange = "$startTime - $endTime"
        
        quality = sleepRecord.sleepQuality
    } else {
        duration = "--h --m"
        timeRange = "-- : -- - -- : --"
        quality = "No Data"
    }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Last Night Sleep",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFA855F7).copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = quality, color = Color(0xFFA855F7), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(brush = Brush.linearGradient(colors = listOf(Color(0xFFA855F7), Color(0xFF3B82F6))))
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.icon_kasur),
                        contentDescription = "Bed",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = duration, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                    Text(text = "Duration", fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(text = timeRange.replace(" - ", "\n"), textAlign = TextAlign.End, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun MoodCardFromSleep(sleepRecord: SleepRecordEntity?) {
    val moodEmojis = listOf("😢", "🙁", "😐", "🙂", "😄")
    val moodLabels = listOf("Very Sad", "Sad", "Neutral", "Happy", "Very Happy")
    val moodDescriptions = listOf("Feeling down", "Not great", "Just okay", "Feeling good", "Feeling great")
    
    val emoji: String
    val mood: String
    val description: String
    
    if (sleepRecord != null) {
        val index = (sleepRecord.moodLevel - 1).coerceIn(0, 4)
        emoji = moodEmojis[index]
        mood = moodLabels[index]
        description = moodDescriptions[index]
    } else {
        emoji = "😐"
        mood = "No Data"
        description = "Record your sleep to track mood"
    }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Mood Saat Bangun", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(painter = painterResource(id = R.drawable.icon_love_mood), contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = emoji, fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = mood, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                        Text(text = description, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionButtons(
    onAddSleepClick: () -> Unit,
    onAddMoodClick: () -> Unit
) {
    val purpleStart = Color(0xFFA855F7)
    Button(
        onClick = onAddSleepClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(brush = Brush.horizontalGradient(listOf(purpleStart, Color(0xFF9333EA)))), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painter = painterResource(id = R.drawable.icon_plus), contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Record Sleep & Mood", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}



// --- BOTTOM NAV (ICON SERAGAM) ---
@Composable
fun BottomNavigationBar(
    onHomeClick: () -> Unit,
    onStatsClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        val items = listOf("Home", "Stats", "History", "Profile")
        val icons = listOf(
            R.drawable.icon_home,
            R.drawable.icon_analis,
            R.drawable.icon_history,
            R.drawable.icon_profile
        )
        val selectedItem = 0 // Untuk saat ini, Home dianggap aktif

        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = {
                    // Box untuk memaksa container icon ukurannya sama persis (24dp)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = icons[index]),
                            contentDescription = item,
                            modifier = Modifier.fillMaxSize(), // Icon mengisi box 24dp
                            tint = if (selectedItem == index) Color(0xFFA855F7) else Color.Gray
                        )
                    }
                },
                label = {
                    Text(
                        text = item,
                        fontSize = 10.sp,
                        fontWeight = if (selectedItem == index) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedItem == index) Color(0xFFA855F7) else Color.Gray
                    )
                },
                selected = selectedItem == index,
                onClick = {
                    when (index) {
                        0 -> onHomeClick()
                        1 -> onStatsClick()
                        2 -> onHistoryClick()
                        3 -> onProfileClick()
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.White
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
