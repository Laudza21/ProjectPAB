package com.example.projectpab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.projectpab.ui.home.HomeScreen
import com.example.projectpab.ui.login.LoginScreen
import com.example.projectpab.ui.login.RegisterScreen
import com.example.projectpab.ui.mood.AddMoodScreen
import com.example.projectpab.ui.sleep.AddSleepScreen
import com.example.projectpab.ui.sleep.EditSleepScreen
import com.example.projectpab.ui.splash.MindSleepSplashScreen
import com.example.projectpab.ui.stats.StatsScreen
import com.example.projectpab.data.SleepRecordEntity
import com.example.projectpab.ui.history.HistoryScreenNew
import com.example.projectpab.ui.profile.ProfileScreen
import com.example.projectpab.ui.theme.ProjectPABTheme
import com.example.projectpab.ui.welcome.WelcomeScreen

// Enum untuk daftar status layar agar rapi
enum class AppScreen {
    SPLASH,
    WELCOME,
    LOGIN,
    REGISTER,
    HOME,
    ADD_SLEEP,
    ADD_MOOD,
    STATS,
    HISTORY,
    PROFILE,
    EDIT_SLEEP
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjectPABTheme {
                val context = LocalContext.current

                // Menggunakan underscore (_) karena kita ingin full screen (mengatur padding sendiri di tiap screen)
                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->

                    // State untuk menentukan layar mana yang aktif
                    // Default awal adalah SPLASH
                    var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
                    var sleepRecordToEdit by remember { mutableStateOf<SleepRecordEntity?>(null) }

                    // Navigasi antar layar
                    when (currentScreen) {
                        AppScreen.SPLASH -> {
                            MindSleepSplashScreen(
                                onTimeout = {
                                    // Setelah delay 3 detik di Splash, pindah ke Welcome
                                    currentScreen = AppScreen.WELCOME
                                }
                            )
                        }
                        AppScreen.WELCOME -> {
                            WelcomeScreen(
                                onGetStartedClick = {
                                    // Klik tombol "Get Started", pindah ke Login
                                    currentScreen = AppScreen.LOGIN
                                }
                            )
                        }
                        AppScreen.LOGIN -> {
                            LoginScreen(
                                onLoginSuccess = {
                                    // Jika login berhasil, masuk ke Dashboard Utama (HOME)
                                    currentScreen = AppScreen.HOME
                                },
                                onRegisterClick = {
                                    // Klik "Create Account", pindah ke Register
                                    currentScreen = AppScreen.REGISTER
                                }
                            )
                        }
                        AppScreen.REGISTER -> {
                            RegisterScreen(
                                onRegisterSuccess = {
                                    // Setelah sukses buat akun, kembali ke Login
                                    currentScreen = AppScreen.LOGIN
                                },
                                onLoginClick = {
                                    // Klik "Sign In", kembali ke Login
                                    currentScreen = AppScreen.LOGIN
                                }
                            )
                        }
                        AppScreen.HOME -> {
                            // Tampilkan Dashboard Utama
                            HomeScreen(
                                onAddSleepClick = { currentScreen = AppScreen.ADD_SLEEP },
                                onAddMoodClick = { currentScreen = AppScreen.ADD_SLEEP }, // Mood digabung dengan sleep
                                onStatsClick = { currentScreen = AppScreen.STATS },
                                onHistoryClick = { currentScreen = AppScreen.HISTORY },
                                onProfileClick = { currentScreen = AppScreen.PROFILE }
                            )
                        }
                        AppScreen.ADD_SLEEP -> {
                            AddSleepScreen(
                                onBackClick = { currentScreen = AppScreen.HOME },
                                onSaved = { currentScreen = AppScreen.HOME }
                            )
                        }
                        AppScreen.ADD_MOOD -> {
                            AddMoodScreen(
                                onBackClick = { currentScreen = AppScreen.HOME },
                                onSaved = { currentScreen = AppScreen.HOME }
                            )
                        }
                        AppScreen.STATS -> {
                            StatsScreen(
                                onBackClick = { currentScreen = AppScreen.HOME }
                            )
                        }
                        AppScreen.HISTORY -> {
                            HistoryScreenNew(
                                onBackClick = { currentScreen = AppScreen.HOME },
                                onEditClick = { record ->
                                    sleepRecordToEdit = record
                                    currentScreen = AppScreen.EDIT_SLEEP
                                }
                            )
                        }
                        AppScreen.EDIT_SLEEP -> {
                            sleepRecordToEdit?.let { record ->
                                EditSleepScreen(
                                    record = record,
                                    onBackClick = { currentScreen = AppScreen.HISTORY },
                                    onSaved = { currentScreen = AppScreen.HISTORY }
                                )
                            }
                        }
                        AppScreen.PROFILE -> {
                            ProfileScreen(
                                onBackClick = { currentScreen = AppScreen.HOME }
                            )
                        }
                    }
                }
            }
        }
    }
}
