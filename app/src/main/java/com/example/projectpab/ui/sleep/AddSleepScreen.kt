package com.example.projectpab.ui.sleep

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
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
import com.example.projectpab.data.SleepRecordEntity
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun AddSleepScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)
    val bgLight = Color(0xFFF3F4F6)

    val context = LocalContext.current
    val repository = remember { MindSleepRepository.getInstance(context) }
    val scope = rememberCoroutineScope()

    var bedHour by remember { mutableStateOf(22) }
    var bedMinute by remember { mutableStateOf(30) }
    var wakeHour by remember { mutableStateOf(6) }
    var wakeMinute by remember { mutableStateOf(30) }
    var sleepQuality by remember { mutableStateOf("Tidur Nyenyak") }
    var moodLevel by remember { mutableStateOf(3) } // 1-5 mood saat bangun
    var note by remember { mutableStateOf("") }
    var expandedQuality by remember { mutableStateOf(false) }

    val durationMinutes by derivedStateOf {
        calculateDurationMinutes(bedHour, bedMinute, wakeHour, wakeMinute)
    }
    val durationText by derivedStateOf {
        val h = durationMinutes / 60
        val m = durationMinutes % 60
        "${h}h ${m.toString().padStart(2, '0')}m"
    }
    val sleepScore by derivedStateOf {
        calculateSleepScore(durationMinutes, sleepQuality, moodLevel)
    }

    fun openTimePicker(
        isBedTime: Boolean
    ) {
        val initialHour = if (isBedTime) bedHour else wakeHour
        val initialMinute = if (isBedTime) bedMinute else wakeMinute

        TimePickerDialog(
            context,
            { _, hour: Int, minute: Int ->
                if (isBedTime) {
                    bedHour = hour
                    bedMinute = minute
                } else {
                    wakeHour = hour
                    wakeMinute = minute
                }
            },
            initialHour,
            initialMinute,
            true
        ).show()
    }

    Scaffold(
        containerColor = bgLight
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(purpleStart, blueEnd)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Header dengan tombol back
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Add Sleep Record",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Catat jam tidur dan kualitas tidurmu malam ini.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Spacer(modifier = Modifier.height(12.dp))

                // Card utama
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Bedtime
                        SleepTimeRow(
                            title = "Bedtime",
                            iconRes = R.drawable.icon_bulan,
                            timeText = formatTime(bedHour, bedMinute),
                            onClick = { openTimePicker(isBedTime = true) }
                        )

                        // Wake time
                        SleepTimeRow(
                            title = "Wake Time",
                            iconRes = R.drawable.icon_kasur,
                            timeText = formatTime(wakeHour, wakeMinute),
                            onClick = { openTimePicker(isBedTime = false) }
                        )

                        Divider(color = Color(0xFFE5E7EB))

                        // Duration
                        Column {
                            Text(
                                text = "Total Duration",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF4B5563)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = durationText,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827)
                            )
                        }

                        // Sleep quality dropdown
                        Column {
                            Text(
                                text = "Sleep Quality",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF4B5563)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box {
                                OutlinedButton(
                                    onClick = { expandedQuality = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color(0xFFF9FAFB)
                                    )
                                ) {
                                    Text(
                                        text = sleepQuality,
                                        modifier = Modifier.weight(1f),
                                        color = Color(0xFF111827)
                                    )
                                    Icon(
                                        painter = painterResource(id = R.drawable.icon_bulan),
                                        contentDescription = "Dropdown",
                                        tint = Color(0xFF6B7280)
                                    )
                                }
                                DropdownMenu(
                                    expanded = expandedQuality,
                                    onDismissRequest = { expandedQuality = false }
                                ) {
                                    listOf("Tidur Nyenyak", "Tidur Kurang Nyenyak", "Tidur Tidak Nyenyak").forEach { quality ->
                                        DropdownMenuItem(
                                            text = { Text(quality) },
                                            onClick = {
                                                sleepQuality = quality
                                                expandedQuality = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Mood saat bangun tidur
                        Column {
                            Text(
                                text = "Mood Saat Bangun",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF4B5563)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                val moodEmojis = listOf("😢", "🙁", "😐", "🙂", "😄")
                                moodEmojis.forEachIndexed { index, emoji ->
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (moodLevel == index + 1) Color(0xFFA855F7).copy(alpha = 0.2f)
                                                else Color(0xFFF3F4F6)
                                            )
                                            .clickable { moodLevel = index + 1 },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = emoji, fontSize = 24.sp)
                                    }
                                }
                            }
                        }

                        // Note
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            placeholder = { Text("Catatan singkat (opsional)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 80.dp),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                // Sleep score card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Estimated Sleep Score",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF4B5563)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$sleepScore / 100",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2563EB)
                            )
                        }
                        Icon(
                            painter = painterResource(id = R.drawable.icon_statistic),
                            contentDescription = null,
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Save button
                Button(
                    onClick = {
                        scope.launch {
                            val (startMillis, endMillis) = buildSleepMillis(
                                bedHour,
                                bedMinute,
                                wakeHour,
                                wakeMinute
                            )
                            val userId = repository.getCurrentUserId() ?: 0L
                            val entity = SleepRecordEntity(
                                userId = userId,
                                startTimeMillis = startMillis,
                                endTimeMillis = endMillis,
                                sleepQuality = sleepQuality,
                                moodLevel = moodLevel,
                                sleepScore = sleepScore,
                                note = note.ifBlank { null }
                            )
                            repository.insertSleep(entity)
                            onSaved()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(purpleStart, blueEnd)
                                ),
                                shape = RoundedCornerShape(28.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Save Record",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SleepTimeRow(
    title: String,
    iconRes: Int,
    timeText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF9FAFB))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = Color(0xFF6366F1),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280)
                )
                Text(
                    text = timeText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
            }
        }
    }
}

internal fun formatTime(hour: Int, minute: Int): String {
    val h = hour.toString().padStart(2, '0')
    val m = minute.toString().padStart(2, '0')
    return "$h:$m"
}

internal fun calculateDurationMinutes(
    bedHour: Int,
    bedMinute: Int,
    wakeHour: Int,
    wakeMinute: Int
): Int {
    val start = bedHour * 60 + bedMinute
    val end = wakeHour * 60 + wakeMinute
    return if (end >= start) {
        end - start
    } else {
        (24 * 60 - start) + end
    }
}

internal fun calculateSleepScore(
    durationMinutes: Int,
    quality: String,
    moodLevel: Int
): Int {
    val idealMinutes = 8 * 60
    val durationRatio = (durationMinutes.toFloat() / idealMinutes).coerceIn(0f, 1.5f)

    val durationScore = when {
        durationRatio >= 1f -> 50
        durationRatio >= 0.75f -> 40
        durationRatio >= 0.5f -> 30
        else -> 15
    }

    val qualityScore = when (quality) {
        "Tidur Nyenyak" -> 30
        "Tidur Kurang Nyenyak" -> 20
        "Tidur Tidak Nyenyak" -> 10
        else -> 15
    }

    val moodScore = (moodLevel / 5f * 20f).toInt()

    return (durationScore + qualityScore + moodScore).coerceIn(0, 100)
}

internal fun buildSleepMillis(
    bedHour: Int,
    bedMinute: Int,
    wakeHour: Int,
    wakeMinute: Int
): Pair<Long, Long> {
    // SIMPLE LOGIC: Selalu gunakan timestamp terbaru (sekarang) untuk endTime
    // Ini memastikan data terbaru selalu muncul di "Last Sleep"
    
    val now = Calendar.getInstance()
    val currentTimeMillis = System.currentTimeMillis()
    
    // EndTime = waktu bangun (gunakan timestamp mendekati sekarang)
    val endCal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, wakeHour)
        set(Calendar.MINUTE, wakeMinute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        
        // Jika jam bangun belum terjadi hari ini, mundur 1 hari
        if (timeInMillis > currentTimeMillis) {
            add(Calendar.DAY_OF_MONTH, -1)
        }
    }
    
    // StartTime = waktu tidur
    val startCal = Calendar.getInstance().apply {
        timeInMillis = endCal.timeInMillis
        
        // Jika jam tidur > jam bangun = tidur lewat tengah malam (mundur 1 hari untuk jam tidur)
        if (bedHour * 60 + bedMinute > wakeHour * 60 + wakeMinute) {
            add(Calendar.DAY_OF_MONTH, -1)
        }
        
        set(Calendar.HOUR_OF_DAY, bedHour)
        set(Calendar.MINUTE, bedMinute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    return startCal.timeInMillis to endCal.timeInMillis
}


