package com.example.projectpab.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectpab.R
import com.example.projectpab.data.MindSleepRepository
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit
) {
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)
    val bgLight = Color(0xFFF3F4F6)
    val scrollState = rememberScrollState()

    val context = LocalContext.current
    val repository = remember { MindSleepRepository.getInstance(context) }

    // Get streak data
    val endOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
    }.timeInMillis

    val startOf30Days = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -30)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }.timeInMillis

    val userId = repository.getCurrentUserId() ?: 0L
    
    val sleepRecords by repository.observeSleepsInRange(userId, startOf30Days, endOfToday)
        .collectAsState(initial = emptyList())

    val moodRecords by repository.observeMoodsInRange(userId, startOf30Days, endOfToday)
        .collectAsState(initial = emptyList())

    // Calculate streak
    val streak = remember(sleepRecords) {
        calculateStreak(sleepRecords)
    }

    // Habit tracking state
    var todayHabits by remember { mutableStateOf(loadTodayHabits()) }

    Scaffold(
        containerColor = bgLight
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header gradient background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(purpleStart, blueEnd)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Profile",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Profile Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "👤",
                            fontSize = 48.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "MindSleep User",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Better sleep, better life",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Content Cards
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Streak Card
                    StreakCard(
                        streak = streak,
                        totalRecords = sleepRecords.size
                    )

                    // Achievements Card
                    AchievementsCard(
                        sleepCount = sleepRecords.size,
                        moodCount = moodRecords.size,
                        streak = streak
                    )

                    // Habit Tracker Card
                    HabitTrackerCard(
                        habits = todayHabits,
                        onHabitToggle = { index ->
                            todayHabits = todayHabits.toMutableList().apply {
                                this[index] = this[index].copy(isCompleted = !this[index].isCompleted)
                            }
                            saveTodayHabits(todayHabits)
                        }
                    )

                    // Stats Summary Card
                    StatsSummaryCard(
                        sleepRecords = sleepRecords,
                        moodRecords = moodRecords
                    )

                    // Settings Card
                    SettingsCard()

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun StreakCard(streak: Int, totalRecords: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFFBBF24), Color(0xFFF59E0B))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🔥",
                    fontSize = 36.sp
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column {
                Text(
                    text = "Current Streak",
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = streak.toString(),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Text(
                        text = " days",
                        fontSize = 16.sp,
                        color = Color(0xFF9CA3AF),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Text(
                    text = "$totalRecords total records",
                    fontSize = 12.sp,
                    color = Color(0xFF9CA3AF)
                )
            }
        }
    }
}

@Composable
private fun AchievementsCard(
    sleepCount: Int,
    moodCount: Int,
    streak: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Achievements",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Icon(
                    painter = painterResource(id = R.drawable.icon_statistic),
                    contentDescription = null,
                    tint = Color(0xFFA855F7),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Achievement badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AchievementBadge(
                    emoji = "🌙",
                    title = "Sleep Tracker",
                    subtitle = "$sleepCount nights",
                    isUnlocked = sleepCount >= 7,
                    requirement = "Track 7 nights"
                )
                AchievementBadge(
                    emoji = "😊",
                    title = "Mood Master",
                    subtitle = "$moodCount records",
                    isUnlocked = moodCount >= 7,
                    requirement = "Log 7 moods"
                )
                AchievementBadge(
                    emoji = "🔥",
                    title = "Consistent",
                    subtitle = "$streak days",
                    isUnlocked = streak >= 7,
                    requirement = "7-day streak"
                )
            }
        }
    }
}

@Composable
private fun AchievementBadge(
    emoji: String,
    title: String,
    subtitle: String,
    isUnlocked: Boolean,
    requirement: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(90.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(
                    if (isUnlocked) {
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFA855F7), Color(0xFF3B82F6))
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFE5E7EB), Color(0xFFD1D5DB))
                        )
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emoji,
                fontSize = 32.sp,
                modifier = Modifier.alpha(if (isUnlocked) 1f else 0.4f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isUnlocked) Color(0xFF111827) else Color(0xFF9CA3AF),
            textAlign = TextAlign.Center
        )

        Text(
            text = if (isUnlocked) subtitle else requirement,
            fontSize = 9.sp,
            color = Color(0xFF9CA3AF),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HabitTrackerCard(
    habits: List<HabitItem>,
    onHabitToggle: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Habits",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Text(
                    text = "${habits.count { it.isCompleted }}/${habits.size}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFA855F7)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            habits.forEachIndexed { index, habit ->
                HabitItemRow(
                    habit = habit,
                    onToggle = { onHabitToggle(index) }
                )
                if (index < habits.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun HabitItemRow(
    habit: HabitItem,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF9FAFB))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = habit.isCompleted,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFFA855F7),
                uncheckedColor = Color(0xFFD1D5DB)
            )
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = habit.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (habit.isCompleted) Color(0xFF9CA3AF) else Color(0xFF111827)
            )
            Text(
                text = habit.description,
                fontSize = 12.sp,
                color = Color(0xFF9CA3AF)
            )
        }

        Text(
            text = habit.emoji,
            fontSize = 24.sp
        )
    }
}

@Composable
private fun StatsSummaryCard(
    sleepRecords: List<com.example.projectpab.data.SleepRecordEntity>,
    moodRecords: List<com.example.projectpab.data.MoodRecordEntity>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Overall Statistics",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF374151)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    icon = R.drawable.icon_kasur,
                    value = sleepRecords.size.toString(),
                    label = "Sleep Records",
                    color = Color(0xFFA855F7)
                )
                StatItem(
                    icon = R.drawable.icon_love_mood,
                    value = moodRecords.size.toString(),
                    label = "Mood Records",
                    color = Color(0xFF3B82F6)
                )
                StatItem(
                    icon = R.drawable.icon_statistic,
                    value = "${sleepRecords.size + moodRecords.size}",
                    label = "Total Entries",
                    color = Color(0xFF10B981)
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    icon: Int,
    value: String,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111827)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF9CA3AF),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SettingsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Settings",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF374151)
            )

            Spacer(modifier = Modifier.height(16.dp))

            SettingItem(
                icon = R.drawable.icon_notifikasi,
                title = "Notifications",
                subtitle = "Manage app notifications"
            )

            Spacer(modifier = Modifier.height(12.dp))

            SettingItem(
                icon = R.drawable.icon_profile,
                title = "Account",
                subtitle = "Edit profile information"
            )

            Spacer(modifier = Modifier.height(12.dp))

            SettingItem(
                icon = R.drawable.icon_bulan,
                title = "Sleep Goal",
                subtitle = "Set your daily sleep target"
            )
        }
    }
}

@Composable
private fun SettingItem(
    icon: Int,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF9FAFB))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = Color(0xFF6B7280),
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF111827)
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color(0xFF9CA3AF)
            )
        }

        Icon(
            painter = painterResource(id = R.drawable.icon_notifikasi),
            contentDescription = null,
            tint = Color(0xFFD1D5DB),
            modifier = Modifier.size(16.dp)
        )
    }
}

// Helper classes and functions
data class HabitItem(
    val title: String,
    val description: String,
    val emoji: String,
    val isCompleted: Boolean = false
)

private fun loadTodayHabits(): List<HabitItem> {
    return listOf(
        HabitItem(
            title = "Sleep before 11 PM",
            description = "Get to bed early for better rest",
            emoji = "🌙",
            isCompleted = false
        ),
        HabitItem(
            title = "No phone 30min before bed",
            description = "Reduce blue light exposure",
            emoji = "📱",
            isCompleted = false
        ),
        HabitItem(
            title = "Track today's mood",
            description = "Record how you're feeling",
            emoji = "😊",
            isCompleted = false
        ),
        HabitItem(
            title = "8 hours of sleep",
            description = "Aim for sufficient rest time",
            emoji = "💤",
            isCompleted = false
        )
    )
}

private fun saveTodayHabits(habits: List<HabitItem>) {
    // In real app, save to SharedPreferences or database
}

private fun calculateStreak(sleepRecords: List<com.example.projectpab.data.SleepRecordEntity>): Int {
    if (sleepRecords.isEmpty()) return 0

    val calendar = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    // Group records by date
    val recordDates = sleepRecords.map { record ->
        calendar.timeInMillis = record.endTimeMillis
        dateFormat.format(calendar.time)
    }.toSet().sortedDescending()

    if (recordDates.isEmpty()) return 0

    // Check if there's a record for today or yesterday
    val today = dateFormat.format(Date())
    calendar.timeInMillis = System.currentTimeMillis()
    calendar.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = dateFormat.format(calendar.time)

    if (!recordDates.contains(today) && !recordDates.contains(yesterday)) {
        return 0
    }

    // Calculate consecutive days
    var streak = 0
    calendar.timeInMillis = System.currentTimeMillis()
    
    for (i in 0 until 30) {
        val checkDate = dateFormat.format(calendar.time)
        if (recordDates.contains(checkDate)) {
            streak++
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        } else {
            break
        }
    }

    return streak
}
