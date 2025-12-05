# MindSleep - Sleep & Mood Tracking App

**MindSleep** adalah aplikasi mobile Android yang dirancang untuk membantu pengguna memantau kualitas tidur dan kondisi suasana hati (mood) sebagai upaya meningkatkan kesehatan mental dan kesejahteraan hidup.

## 📱 Fitur Utama

### ✅ Sudah Diimplementasikan

1. **Splash Screen & Welcome Screen**

   - Animasi splash screen dengan logo aplikasi
   - Welcome screen dengan pengenalan aplikasi

2. **Autentikasi**

   - Login Screen - untuk masuk ke aplikasi
   - Register Screen - untuk membuat akun baru
   - Desain modern dengan gradient purple-blue

3. **Dashboard / Home Screen**

   - Sleep Score Card - menampilkan skor kualitas tidur
   - Last Night Sleep Card - detail tidur terakhir (durasi, waktu)
   - Today's Mood Card - mood terkini pengguna
   - Quick Action Buttons - tombol cepat untuk menambah data
   - Weekly Sleep Chart - grafik tidur 7 hari terakhir
   - **Terintegrasi dengan Database Real-time** menggunakan Flow & Room

4. **Add Sleep Screen**

   - Time Picker untuk memilih jam tidur dan bangun
   - Sleep Quality Rating (1-5 bintang)
   - Automatic Sleep Score Calculation
   - Notes/catatan opsional
   - Kalkulasi durasi otomatis

5. **Add Mood Screen**

   - 5 level mood dengan emoji (Very Sad - Very Happy)
   - Intensity slider untuk mengukur intensitas mood
   - Catatan mood opsional
   - Timestamp otomatis

6. **Stats Screen (Weekly Insights)** ⭐ BARU

   - Average Sleep Duration & Score
   - Sleep Duration Trend Chart (7 hari)
   - Mood Pattern Analysis
   - **Insights & Recommendations** otomatis berdasarkan data:
     - Rekomendasi jika tidur kurang
     - Evaluasi konsistensi jadwal tidur
     - Korelasi antara sleep quality & mood
   - Sleep Quality Distribution

7. **History Screen** ⭐ BARU

   - Tab untuk Sleep Records dan Mood Records
   - List lengkap riwayat data (30 hari terakhir)
   - Detail setiap record dengan timestamp
   - Visual indicator untuk quality/score
   - Support empty state

8. **Profile Screen** ⭐ BARU

   - Streak Counter dengan fire emoji 🔥
   - **Achievements System**:
     - Sleep Tracker Badge (7+ nights)
     - Mood Master Badge (7+ records)
     - Consistent Badge (7-day streak)
   - **Habit Tracker** untuk kebiasaan harian:
     - Sleep before 11 PM
     - No phone 30min before bed
     - Track today's mood
     - 8 hours of sleep
   - Overall Statistics
   - Settings Section

9. **Database (Room)**

   - SleepRecordEntity - menyimpan data tidur
   - MoodRecordEntity - menyimpan data mood
   - DAO dengan query Flow untuk reactive data
   - Repository pattern untuk data management
   - Singleton pattern untuk thread-safety

10. **Bottom Navigation**
    - Home, Stats, History, Profile
    - Icon yang konsisten dan responsive

## 🎨 Design System

### Color Palette

- **Primary Gradient**: Purple (#A855F7) → Blue (#3B82F6)
- **Background**: Light Gray (#F3F4F6)
- **Cards**: White dengan rounded corners 24dp
- **Text**: Gray scales untuk hierarchy

### Typography

- **Headings**: Bold, 20-24sp
- **Body**: Medium, 14-16sp
- **Captions**: Regular, 12-13sp

### Components

- Material 3 Design System
- Rounded corners (12-28dp)
- Elevation & shadows untuk depth
- Gradient backgrounds untuk visual appeal

## 🏗️ Arsitektur Aplikasi

```
app/
├── src/main/java/com/example/projectpab/
│   ├── MainActivity.kt                    # Entry point, navigation controller
│   │
│   ├── data/                              # Data Layer
│   │   ├── SleepAndMoodEntities.kt       # Database entities
│   │   ├── SleepAndMoodDao.kt            # Data Access Objects
│   │   ├── MindSleepDatabase.kt          # Room database
│   │   └── MindSleepRepository.kt        # Repository (single source of truth)
│   │
│   └── ui/                                # Presentation Layer
│       ├── splash/
│       │   └── SplashScreen.kt
│       ├── welcome/
│       │   └── WelcomeScreen.kt
│       ├── login/
│       │   ├── LoginScreen.kt
│       │   └── RegisterScreen.kt
│       ├── home/
│       │   └── HomeScreen.kt             # Dashboard dengan data real-time
│       ├── sleep/
│       │   └── AddSleepScreen.kt
│       ├── mood/
│       │   └── AddMoodScreen.kt
│       ├── stats/
│       │   └── StatsScreen.kt            # Weekly insights & recommendations
│       ├── history/
│       │   └── HistoryScreen.kt          # Sleep & mood history
│       ├── profile/
│       │   └── ProfileScreen.kt          # Achievements & habit tracker
│       └── theme/
│           ├── Color.kt
│           ├── Theme.kt
│           └── Type.kt
```

## 🔧 Teknologi yang Digunakan

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Database**: Room (SQLite)
- **Architecture**: Repository Pattern
- **Reactive Programming**: Kotlin Flow & Coroutines
- **Dependency Injection**: Manual (Singleton)
- **Design**: Material 3

## 📊 Fitur Data & Analytics

### Sleep Tracking

- Bedtime & wake time recording
- Duration calculation (automatic)
- Sleep quality rating (1-5 stars)
- Sleep score calculation (0-100)
- Weekly patterns & trends

### Mood Tracking

- 5-level mood scale with emojis
- Intensity measurement (0-1 scale)
- Daily mood logging
- Mood distribution analysis

### Insights Generation

Aplikasi memberikan rekomendasi otomatis berdasarkan:

- **Durasi tidur**: Rekomendasi jika <6 jam atau >9 jam
- **Konsistensi**: Deteksi variasi jadwal tidur >2 jam
- **Kualitas**: Saran untuk meningkatkan sleep quality
- **Korelasi mood-sleep**: Hubungan antara kualitas tidur & mood

### Gamification Elements

- **Streak System**: Tracking consecutive days of logging
- **Achievement Badges**: Unlock badges untuk milestones
- **Habit Tracker**: Daily checklist untuk sleep hygiene
- **Progress Visualization**: Charts & statistics

## 🚀 Cara Menjalankan Aplikasi

1. **Prerequisites**:

   - Android Studio (terbaru)
   - JDK 11 atau lebih tinggi
   - Android SDK (min SDK 24, target SDK 36)

2. **Clone & Build**:

   ```bash
   # Buka project di Android Studio
   # Sync Gradle
   # Run pada emulator atau device fisik
   ```

3. **Database**:
   - Database akan dibuat otomatis saat first run
   - Lokasi: `/data/data/com.example.projectpab/databases/mindsleep.db`

## 📈 Flow Penggunaan Aplikasi

1. **First Launch**

   - Splash Screen (3 detik)
   - Welcome Screen
   - Login/Register

2. **Daily Usage**

   - View Dashboard (sleep score, last sleep, mood)
   - Add Sleep Record (pagi hari)
   - Add Mood Record (kapan saja)
   - Check Weekly Stats untuk insight
   - Review History untuk tracking

3. **Long-term**
   - Build streak untuk konsistensi
   - Unlock achievements
   - Complete daily habits
   - Monitor improvement melalui insights

## 🎯 Tujuan & Manfaat

### Untuk Pengguna

- ✅ Meningkatkan kesadaran akan pentingnya tidur berkualitas
- ✅ Membantu mengelola kesehatan mental melalui mood tracking
- ✅ Memberikan insight untuk perbaikan sleep hygiene
- ✅ Motivasi melalui gamification (streak, badges)
- ✅ Data-driven approach untuk lifestyle improvement

### Untuk Kesehatan

- Mencegah sleep deprivation
- Mendeteksi pola tidur tidak sehat
- Korelasi mood dengan kualitas tidur
- Habit formation untuk sleep hygiene
- Early warning untuk masalah kesehatan mental

## 🔮 Future Enhancements (Opsional)

Fitur yang dapat dikembangkan di masa depan:

- [ ] Export data ke CSV/PDF
- [ ] Cloud sync & backup
- [ ] Sleep reminder notifications
- [ ] Integration dengan wearables (smartwatch)
- [ ] Machine learning untuk prediksi
- [ ] Social features (compare dengan teman)
- [ ] Advanced analytics (REM cycle, deep sleep)
- [ ] Meditation & relaxation content
- [ ] Sleep sound/white noise
- [ ] Dream journal

## 👨‍💻 Developer Notes

### Design Decisions

- **Mengapa tidak pakai ViewModel?**: Untuk proyek PAB, fokus pada fundamentals. Repository + Flow sudah cukup untuk reactive data. ViewModel dapat ditambahkan untuk production app.
- **Mengapa manual navigation?**: Enum-based navigation sederhana dan mudah dipahami untuk pembelajaran. Jetpack Navigation Compose bisa diimplementasikan nanti.
- **Mengapa dummy auth?**: Fokus pada core features (sleep & mood tracking). Authentication sesungguhnya dengan backend dapat ditambahkan kemudian.

### Code Quality

- ✅ Clean Architecture principles
- ✅ Separation of Concerns
- ✅ Reusable components
- ✅ Type-safe
- ✅ No errors atau warnings
- ✅ Consistent naming conventions
- ✅ Comments di bagian penting

### Testing Strategy

- Manual testing untuk semua flow
- Database persistence testing
- UI component testing
- Edge cases handling (empty states, null data)

## 📝 Changelog

### Version 1.0 (Current)

- ✅ Complete UI implementation
- ✅ Database integration dengan Flow
- ✅ Real-time data binding
- ✅ Stats, History, Profile screens
- ✅ Insights & recommendations system
- ✅ Achievement & habit tracking
- ✅ Weekly chart dengan real data

### Version 0.5 (Previous)

- Basic UI screens
- Database setup
- Add sleep & mood functionality

## 📄 License

Proyek ini dibuat untuk keperluan tugas Pemrograman Aplikasi Bergerak (PAB).

## 🙏 Credits

Developed with ❤️ using:

- Kotlin & Jetpack Compose
- Material Design 3
- Room Database
- Android Studio

---

**MindSleep** - Better Sleep, Better Life 🌙💙
