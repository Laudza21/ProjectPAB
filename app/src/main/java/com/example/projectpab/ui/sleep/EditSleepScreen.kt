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
fun EditSleepScreen(
    record: SleepRecordEntity,
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val purpleStart = Color(0xFFA855F7)
    val blueEnd = Color(0xFF3B82F6)
    val bgLight = Color(0xFFF3F4F6)

    val context = LocalContext.current
    val repository = remember { MindSleepRepository.getInstance(context) }
    val scope = rememberCoroutineScope()

    // Initialize with existing record data
    val startCal = Calendar.getInstance().apply { timeInMillis = record.startTimeMillis }
    val endCal = Calendar.getInstance().apply { timeInMillis = record.endTimeMillis }

    var bedHour by remember { mutableStateOf(startCal.get(Calendar.HOUR_OF_DAY)) }
    var bedMinute by remember { mutableStateOf(startCal.get(Calendar.MINUTE)) }
    var wakeHour by remember { mutableStateOf(endCal.get(Calendar.HOUR_OF_DAY)) }
    var wakeMinute by remember { mutableStateOf(endCal.get(Calendar.MINUTE)) }
    var sleepQuality by remember { mutableStateOf(record.sleepQuality) }
    var moodLevel by remember { mutableStateOf(record.moodLevel) }
    var note by remember { mutableStateOf(record.note ?: "") }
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

    fun openTimePicker(isBedTime: Boolean) {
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
                            text = "Edit Sleep Record",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Update your sleep data",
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

                // Update button
                Button(
                    onClick = {
                        scope.launch {
                            val (startMillis, endMillis) = buildSleepMillis(
                                bedHour,
                                bedMinute,
                                wakeHour,
                                wakeMinute
                            )
                            val updatedEntity = record.copy(
                                startTimeMillis = startMillis,
                                endTimeMillis = endMillis,
                                sleepQuality = sleepQuality,
                                moodLevel = moodLevel,
                                sleepScore = sleepScore,
                                note = note.ifBlank { null }
                            )
                            repository.insertSleep(updatedEntity)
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
                            text = "Update Record",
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
