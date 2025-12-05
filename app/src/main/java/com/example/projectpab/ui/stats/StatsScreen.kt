package com.example.projectpab.ui.stats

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
import com.example.projectpab.data.MoodRecordEntity
import com.example.projectpab.data.SleepRecordEntity
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    onBackClick: () -> Unit
) {
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)
    val bgLight = Color(0xFFF3F4F6)
    
    val context = LocalContext.current
    val repository = remember { MindSleepRepository.getInstance(context) }
    val scrollState = rememberScrollState()

    // Get data for last 7 days
    val calendar = Calendar.getInstance()
    val endOfToday = calendar.apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
    }.timeInMillis

    val startOfWeek = Calendar.getInstance().apply {
        timeInMillis = endOfToday
        add(Calendar.DAY_OF_YEAR, -6)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }.timeInMillis

    val userId = repository.getCurrentUserId() ?: 0L
    
    val sleepRecords by repository.observeSleepsInRange(userId, startOfWeek, endOfToday)
        .collectAsState(initial = emptyList())
    
    val moodRecords by repository.observeMoodsInRange(userId, startOfWeek, endOfToday)
        .collectAsState(initial = emptyList())

    // Calculate statistics
    val stats = remember(sleepRecords, moodRecords) {
        calculateWeeklyStats(sleepRecords, moodRecords)
    }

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
                    .height(200.dp)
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
                    Column {
                        Text(
                            text = "Weekly Insights",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Your sleep & mood patterns",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Content cards
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Summary Cards Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryCard(
                            title = "Avg Sleep",
                            value = stats.avgSleepDuration,
                            unit = "hrs",
                            icon = R.drawable.icon_kasur,
                            color = purpleStart,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            title = "Avg Score",
                            value = stats.avgSleepScore.toString(),
                            unit = "/100",
                            icon = R.drawable.icon_statistic,
                            color = blueEnd,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Sleep Chart Card
                    SleepChartCard(sleepRecords = sleepRecords)

                    // Mood Chart Card
                    MoodChartCard(moodRecords = moodRecords)

                    // Insights & Recommendations Card
                    InsightsCard(stats = stats)

                    // Sleep Quality Distribution
                    QualityDistributionCard(sleepRecords = sleepRecords)

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    unit: String,
    icon: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280),
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = unit,
                    fontSize = 14.sp,
                    color = Color(0xFF9CA3AF),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SleepChartCard(sleepRecords: List<SleepRecordEntity>) {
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
                    text = "Sleep Duration Trend",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Text(
                    text = "Last 7 Days",
                    fontSize = 12.sp,
                    color = Color(0xFF9CA3AF)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Chart
            val chartData = prepareChartData(sleepRecords)
            SleepBarChart(data = chartData)
        }
    }
}

@Composable
private fun SleepBarChart(data: List<Pair<String, Float>>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { (day, hours) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                // Duration text
                if (hours > 0) {
                    Text(
                        text = "${hours.roundToInt()}h",
                        fontSize = 10.sp,
                        color = Color(0xFF6B7280),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                } else {
                    Spacer(modifier = Modifier.height(18.dp))
                }

                // Bar
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(if (hours > 0) (hours / 10f * 100).dp else 4.dp)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(
                            if (hours > 0) {
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFA855F7), Color(0xFF3B82F6))
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFE5E7EB), Color(0xFFE5E7EB))
                                )
                            }
                        )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Day label
                Text(
                    text = day,
                    fontSize = 11.sp,
                    color = if (hours > 0) Color(0xFF374151) else Color(0xFF9CA3AF),
                    fontWeight = if (hours > 0) FontWeight.Medium else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun MoodChartCard(moodRecords: List<MoodRecordEntity>) {
    val moodEmojis = listOf("😢", "🙁", "😐", "🙂", "😄")
    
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
                    text = "Mood Patterns",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )
                Icon(
                    painter = painterResource(id = R.drawable.icon_love_mood),
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (moodRecords.isEmpty()) {
                Text(
                    text = "No mood data recorded yet",
                    fontSize = 14.sp,
                    color = Color(0xFF9CA3AF),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                // Mood distribution
                val moodCounts = moodRecords.groupBy { it.moodLevel }.mapValues { it.value.size }
                val avgMood = moodRecords.map { it.moodLevel }.average()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { level ->
                        val count = moodCounts[level] ?: 0
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = moodEmojis[level - 1],
                                fontSize = 32.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (count > 0) Color(0xFFA855F7).copy(alpha = 0.2f)
                                        else Color(0xFFF3F4F6)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = count.toString(),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (count > 0) Color(0xFFA855F7) else Color(0xFF9CA3AF)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFE5E7EB))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Average Mood",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = moodEmojis[avgMood.roundToInt() - 1],
                            fontSize = 28.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Total Records",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = moodRecords.size.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightsCard(stats: WeeklyStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.icon_bulan),
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Insights & Recommendations",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF92400E)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            stats.insights.forEach { insight ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Text(
                        text = "•",
                        fontSize = 16.sp,
                        color = Color(0xFFF59E0B),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = insight,
                        fontSize = 14.sp,
                        color = Color(0xFF78350F),
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun QualityDistributionCard(sleepRecords: List<SleepRecordEntity>) {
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
                text = "Sleep Quality Distribution",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF374151)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (sleepRecords.isEmpty()) {
                Text(
                    text = "No sleep data recorded yet",
                    fontSize = 14.sp,
                    color = Color(0xFF9CA3AF),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                val qualityCounts = sleepRecords.groupBy { it.sleepQuality }.mapValues { it.value.size }
                val total = sleepRecords.size

                listOf("Tidur Nyenyak", "Tidur Kurang Nyenyak", "Tidur Tidak Nyenyak").forEach { quality ->
                    val count = qualityCounts[quality] ?: 0
                    val percentage = if (total > 0) (count.toFloat() / total * 100).roundToInt() else 0

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quality Label
                        Text(
                            text = when(quality) {
                                "Tidur Nyenyak" -> "😴 Nyenyak"
                                "Tidur Kurang Nyenyak" -> "😐 Kurang"
                                "Tidur Tidak Nyenyak" -> "😵 Tidak"
                                else -> quality
                            },
                            fontSize = 12.sp,
                            modifier = Modifier.width(100.dp),
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF374151)
                        )

                        // Progress bar
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(24.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF3F4F6))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(percentage / 100f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFFA855F7), Color(0xFF3B82F6))
                                        )
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Count
                        Text(
                            text = count.toString(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF374151),
                            modifier = Modifier.width(30.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}

// Helper functions
private data class WeeklyStats(
    val avgSleepDuration: String,
    val avgSleepScore: Int,
    val insights: List<String>
)

private fun calculateWeeklyStats(
    sleepRecords: List<SleepRecordEntity>,
    moodRecords: List<MoodRecordEntity>
): WeeklyStats {
    val insights = mutableListOf<String>()

    if (sleepRecords.isEmpty()) {
        return WeeklyStats(
            avgSleepDuration = "0.0",
            avgSleepScore = 0,
            insights = listOf("Start recording your sleep to get personalized insights!")
        )
    }

    // Calculate averages
    val avgDurationMillis = sleepRecords.map { it.endTimeMillis - it.startTimeMillis }.average()
    val avgDurationHours = avgDurationMillis / (1000 * 60 * 60)
    val avgScore = sleepRecords.map { it.sleepScore }.average().roundToInt()

    // Generate insights
    when {
        avgDurationHours < 6 -> {
            insights.add("Your average sleep is below 6 hours. Try to get at least 7-8 hours of sleep per night.")
            insights.add("Consider setting a consistent bedtime routine to improve sleep duration.")
        }
        avgDurationHours < 7 -> {
            insights.add("You're getting decent sleep, but aim for 7-8 hours for optimal health.")
        }
        avgDurationHours >= 7 && avgDurationHours <= 9 -> {
            insights.add("Great job! Your sleep duration is in the recommended range (7-9 hours).")
        }
        else -> {
            insights.add("You might be oversleeping. Try to maintain 7-9 hours of sleep.")
        }
    }

    // Check consistency
    val bedtimes = sleepRecords.map { 
        val cal = Calendar.getInstance()
        cal.timeInMillis = it.startTimeMillis
        cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }
    
    if (bedtimes.size > 1) {
        val maxDiff = bedtimes.maxOrNull()!! - bedtimes.minOrNull()!!
        if (maxDiff > 120) { // More than 2 hours variation
            insights.add("Try to maintain a consistent sleep schedule. Go to bed and wake up at the same time daily.")
        }
    }

    // Check sleep quality
    val poorQualityCount = sleepRecords.count { it.sleepQuality == "Tidur Tidak Nyenyak" || it.sleepQuality == "Tidur Kurang Nyenyak" }
    val qualityRatio = if (sleepRecords.isNotEmpty()) poorQualityCount.toFloat() / sleepRecords.size else 0f
    if (qualityRatio > 0.5f) {
        insights.add("Your sleep quality could be improved. Avoid screens before bed and create a relaxing environment.")
    }

    // Mood correlation
    if (moodRecords.isNotEmpty()) {
        val avgMood = moodRecords.map { it.moodLevel }.average()
        if (avgMood < 3 && avgScore < 70) {
            insights.add("Better sleep quality may help improve your mood. Focus on establishing good sleep habits.")
        } else if (avgMood >= 4 && avgScore >= 75) {
            insights.add("Great work! There's a positive connection between your good sleep and happy mood.")
        }
    }

    if (insights.isEmpty()) {
        insights.add("Keep up the good work! Your sleep patterns look healthy.")
    }

    return WeeklyStats(
        avgSleepDuration = String.format("%.1f", avgDurationHours),
        avgSleepScore = avgScore,
        insights = insights
    )
}

private fun prepareChartData(sleepRecords: List<SleepRecordEntity>): List<Pair<String, Float>> {
    val calendar = Calendar.getInstance()
    val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
    val result = mutableListOf<Pair<String, Float>>()

    // Last 7 days
    for (i in 6 downTo 0) {
        calendar.timeInMillis = System.currentTimeMillis()
        calendar.add(Calendar.DAY_OF_YEAR, -i)
        
        val dayStart = Calendar.getInstance().apply {
            timeInMillis = calendar.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        val dayEnd = Calendar.getInstance().apply {
            timeInMillis = calendar.timeInMillis
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.timeInMillis

        val dayRecords = sleepRecords.filter { it.endTimeMillis in dayStart..dayEnd }
        val avgHours = if (dayRecords.isNotEmpty()) {
            dayRecords.map { (it.endTimeMillis - it.startTimeMillis) / (1000f * 60 * 60) }.average().toFloat()
        } else {
            0f
        }

        result.add(dayFormat.format(calendar.time) to avgHours)
    }

    return result
}
