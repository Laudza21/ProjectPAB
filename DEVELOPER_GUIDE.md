# Developer Guide - MindSleep

## 📁 Struktur Project Detail

### Package Organization

```
com.example.projectpab/
│
├── MainActivity.kt                 # Entry point & navigation controller
│
├── data/                          # Data Layer (Model & Business Logic)
│   ├── SleepAndMoodEntities.kt   # Database entities (SleepRecordEntity, MoodRecordEntity)
│   ├── SleepAndMoodDao.kt        # Data Access Objects (SleepDao, MoodDao)
│   ├── MindSleepDatabase.kt      # Room Database singleton
│   └── MindSleepRepository.kt    # Repository pattern (data source abstraction)
│
└── ui/                            # UI Layer (Presentation)
    ├── splash/
    │   └── SplashScreen.kt       # Splash screen dengan delay 3 detik
    │
    ├── welcome/
    │   └── WelcomeScreen.kt      # Welcome screen dengan intro text
    │
    ├── login/
    │   ├── LoginScreen.kt        # Login form
    │   └── RegisterScreen.kt     # Registration form
    │
    ├── home/
    │   └── HomeScreen.kt         # Dashboard utama (terintegrasi dengan database)
    │
    ├── sleep/
    │   └── AddSleepScreen.kt     # Form input data tidur
    │
    ├── mood/
    │   └── AddMoodScreen.kt      # Form input mood
    │
    ├── stats/
    │   └── StatsScreen.kt        # Statistik & insights mingguan
    │
    ├── history/
    │   └── HistoryScreen.kt      # Riwayat sleep & mood
    │
    ├── profile/
    │   └── ProfileScreen.kt      # Profile, achievements, habits
    │
    └── theme/
        ├── Color.kt              # Color definitions
        ├── Theme.kt              # Theme configuration
        └── Type.kt               # Typography definitions
```

## 🗄️ Database Schema

### SleepRecordEntity

```kotlin
@Entity(tableName = "sleep_records")
data class SleepRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val startTimeMillis: Long,     // Waktu mulai tidur (timestamp)
    val endTimeMillis: Long,       // Waktu bangun (timestamp)
    val sleepQuality: Int,         // 1-5 (bintang rating)
    val sleepScore: Int,           // 0-100 (calculated)
    val note: String? = null       // Catatan opsional
)
```

**Indexes**: None (small dataset)
**Primary Key**: Auto-increment Long ID

### MoodRecordEntity

```kotlin
@Entity(tableName = "mood_records")
data class MoodRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val timestampMillis: Long,     // Waktu pencatatan
    val moodLevel: Int,            // 1-5 (Very Sad - Very Happy)
    val intensity: Float,          // 0.0f - 1.0f
    val note: String? = null       // Catatan opsional
)
```

## 🔄 Data Flow Architecture

```
UI (Composable)
    ↓ collectAsState()
Flow<Data>
    ↑ emit()
Repository
    ↑ query
DAO (Room)
    ↑ CRUD
Database (SQLite)
```

### Contoh Flow:

1. **Reading Data**:

```kotlin
// Repository
fun observeLastSleep(): Flow<SleepRecordEntity?> =
    sleepDao.observeLastSleep()

// DAO
@Query("SELECT * FROM sleep_records ORDER BY endTimeMillis DESC LIMIT 1")
fun observeLastSleep(): Flow<SleepRecordEntity?>

// UI
val lastSleep by repository.observeLastSleep().collectAsState(initial = null)
```

2. **Writing Data**:

```kotlin
// UI
scope.launch {
    val entity = SleepRecordEntity(...)
    repository.insertSleep(entity)
}

// Repository
suspend fun insertSleep(record: SleepRecordEntity) {
    sleepDao.insert(record)
}

// DAO
@Insert(onConflict = OnConflictStrategy.REPLACE)
suspend fun insert(record: SleepRecordEntity)
```

## 🎨 UI Component Patterns

### Card Components

Setiap card mengikuti pattern:

```kotlin
@Composable
fun ComponentCard(data: DataType?) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Content
        }
    }
}
```

### Gradient Backgrounds

```kotlin
background(
    brush = Brush.verticalGradient(
        colors = listOf(purpleStart, blueEnd)
    )
)
```

### State Management

```kotlin
// Simple state
var value by remember { mutableStateOf(initialValue) }

// Derived state
val computed by derivedStateOf { computation(value) }

// Flow state
val data by flow.collectAsState(initial = defaultValue)
```

## 📊 Business Logic

### Sleep Score Calculation

```kotlin
fun calculateSleepScore(durationMinutes: Int, quality: Int): Int {
    val idealMinutes = 8 * 60
    val durationRatio = (durationMinutes.toFloat() / idealMinutes).coerceIn(0f, 1.5f)

    val durationScore = when {
        durationRatio >= 1f -> 60
        durationRatio >= 0.75f -> 50
        durationRatio >= 0.5f -> 35
        else -> 20
    }

    val qualityScore = (quality / 5f * 40f).toInt()

    return (durationScore + qualityScore).coerceIn(0, 100)
}
```

**Formula**:

- Duration Score (max 60): Based on proximity to 8 hours
- Quality Score (max 40): Based on star rating
- Total: 0-100

### Streak Calculation

```kotlin
fun calculateStreak(sleepRecords: List<SleepRecordEntity>): Int {
    // 1. Check if there's data for today or yesterday
    // 2. Count backwards consecutive days
    // 3. Stop when gap found
    return consecutiveDays
}
```

### Insights Generation

Logic di `StatsScreen.kt`:

```kotlin
when {
    avgDurationHours < 6 ->
        "Your average sleep is below 6 hours. Try to get at least 7-8 hours."
    avgDurationHours < 7 ->
        "You're getting decent sleep, but aim for 7-8 hours."
    avgDurationHours >= 7 && avgDurationHours <= 9 ->
        "Great job! Your sleep duration is in the recommended range."
    else ->
        "You might be oversleeping. Try to maintain 7-9 hours."
}
```

## 🎯 Navigation Flow

```
AppScreen enum class:
- SPLASH → WELCOME
- WELCOME → LOGIN
- LOGIN → HOME (success) | REGISTER
- REGISTER → LOGIN (success)
- HOME ↔ ADD_SLEEP, ADD_MOOD, STATS, HISTORY, PROFILE
```

Implemented dengan simple state:

```kotlin
var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }

when (currentScreen) {
    AppScreen.HOME -> HomeScreen(
        onStatsClick = { currentScreen = AppScreen.STATS }
    )
    // ...
}
```

## 🔧 Utility Functions

### Time Formatting

```kotlin
val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
val dateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
```

### Duration Calculation

```kotlin
fun calculateDurationMinutes(
    bedHour: Int, bedMinute: Int,
    wakeHour: Int, wakeMinute: Int
): Int {
    val start = bedHour * 60 + bedMinute
    val end = wakeHour * 60 + wakeMinute
    return if (end >= start) end - start
           else (24 * 60 - start) + end
}
```

### Time to Millis

```kotlin
fun buildSleepMillis(...): Pair<Long, Long> {
    val startCal = Calendar.getInstance().apply {
        set(year, month, day, bedHour, bedMinute, 0)
    }
    val endCal = Calendar.getInstance().apply {
        if (wakeHour < bedHour) {
            set(year, month, day + 1, wakeHour, wakeMinute, 0)
        } else {
            set(year, month, day, wakeHour, wakeMinute, 0)
        }
    }
    return startCal.timeInMillis to endCal.timeInMillis
}
```

## 🎨 Design Tokens

### Colors

```kotlin
val purpleStart = Color(0xFFA855F7)    // Primary gradient start
val blueEnd = Color(0xFF3B82F6)        // Primary gradient end
val bgLight = Color(0xFFF3F4F6)        // Background
val textPrimary = Color(0xFF111827)    // Headings
val textSecondary = Color(0xFF6B7280)  // Body
val textTertiary = Color(0xFF9CA3AF)   // Captions
```

### Spacing

```kotlin
val spacingXS = 4.dp
val spacingS = 8.dp
val spacingM = 16.dp
val spacingL = 24.dp
val spacingXL = 32.dp
```

### Corner Radius

```kotlin
val radiusS = 12.dp
val radiusM = 16.dp
val radiusL = 24.dp
val radiusXL = 28.dp
```

## 🐛 Common Issues & Solutions

### Issue 1: Data tidak muncul di HomeScreen

**Solusi**: Pastikan Flow di-collect dengan `collectAsState(initial = null)`

### Issue 2: Chart tidak update

**Solusi**: Pastikan `weeklySleeps` di-pass sebagai parameter dan di-observe dengan Flow

### Issue 3: Time picker crash

**Solusi**: Gunakan `LocalContext.current` untuk mendapatkan context

### Issue 4: Database null

**Solusi**: Periksa Room dependencies di `build.gradle.kts`:

```kotlin
implementation("androidx.room:room-runtime:2.6.1")
kapt("androidx.room:room-compiler:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
```

## 📝 Best Practices

### 1. State Management

- Gunakan `remember` untuk state lokal
- Gunakan `derivedStateOf` untuk computed values
- Gunakan `collectAsState()` untuk Flow

### 2. Database Operations

- Selalu gunakan `suspend` untuk write operations
- Gunakan `Flow` untuk reactive reads
- Wrap insert dalam `coroutineScope.launch`

### 3. UI Performance

- Lazy loading untuk long lists (`LazyColumn`)
- Avoid recomposition dengan `remember`
- Use `derivedStateOf` untuk expensive calculations

### 4. Error Handling

- Provide empty states untuk no data
- Null-safety dengan `?.` operator
- Default values untuk nullable types

## 🧪 Testing Checklist

- [ ] Add sleep record → Check HomeScreen updates
- [ ] Add mood record → Check HomeScreen mood card
- [ ] Check weekly chart dengan data
- [ ] View stats screen dengan multiple records
- [ ] View history (sleep & mood tabs)
- [ ] Check profile streak calculation
- [ ] Toggle habits → persist state
- [ ] Check achievements unlock conditions
- [ ] Empty states handling
- [ ] Navigation flow: Splash → Welcome → Login → Home

## 🚀 Build & Deploy

### Debug Build

```bash
./gradlew assembleDebug
```

### Release Build

```bash
./gradlew assembleRelease
```

### Install to Device

```bash
./gradlew installDebug
```

### Clean Build

```bash
./gradlew clean build
```

## 📚 References

- [Jetpack Compose Docs](https://developer.android.com/jetpack/compose)
- [Room Database Guide](https://developer.android.com/training/data-storage/room)
- [Material Design 3](https://m3.material.io/)
- [Kotlin Flow](https://kotlinlang.org/docs/flow.html)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

---

Happy Coding! 🚀
