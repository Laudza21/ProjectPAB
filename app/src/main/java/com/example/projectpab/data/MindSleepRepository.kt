package com.example.projectpab.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class MindSleepRepository private constructor(
    private val userDao: UserDao,
    private val sleepDao: SleepDao,
    private val moodDao: MoodDao,
    private val userPreferences: UserPreferences
) {

    // User operations
    suspend fun register(username: String, password: String, fullName: String): Result<UserEntity> {
        return try {
            // Check if username already exists
            val existing = userDao.getUserByUsername(username)
            if (existing != null) {
                return Result.failure(Exception("Username already exists"))
            }

            val user = UserEntity(
                username = username,
                password = password, // In production, hash this!
                fullName = fullName
            )
            val userId = userDao.insert(user)
            val savedUser = user.copy(id = userId)
            
            // Auto login after register
            userPreferences.saveUserSession(userId, username, fullName)
            
            Result.success(savedUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(username: String, password: String): Result<UserEntity> {
        return try {
            val user = userDao.login(username, password)
            if (user != null) {
                userPreferences.saveUserSession(user.id, user.username, user.fullName)
                Result.success(user)
            } else {
                Result.failure(Exception("Invalid username or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        userPreferences.clearSession()
    }

    fun getCurrentUserId(): Long {
        return userPreferences.getUserId()
    }

    fun getCurrentUsername(): String {
        return userPreferences.getUsername()
    }

    fun getCurrentFullName(): String {
        return userPreferences.getFullName()
    }

    fun isLoggedIn(): Boolean {
        return userPreferences.isLoggedIn()
    }

    // Sleep operations (filtered by userId)
    suspend fun insertSleep(record: SleepRecordEntity) {
        sleepDao.insert(record)
    }

    suspend fun deleteSleep(record: SleepRecordEntity) {
        sleepDao.deleteById(record.id)
    }

    fun observeLastSleep(userId: Long): Flow<SleepRecordEntity?> = 
        sleepDao.observeLastSleep(userId)

    fun observeSleepsInRange(userId: Long, fromMillis: Long, toMillis: Long): Flow<List<SleepRecordEntity>> =
        sleepDao.observeSleepsInRange(userId, fromMillis, toMillis)

    // Mood operations (filtered by userId)
    suspend fun insertMood(record: MoodRecordEntity) {
        moodDao.insert(record)
    }

    fun observeLatestMood(userId: Long): Flow<MoodRecordEntity?> = 
        moodDao.observeLatestMood(userId)

    fun observeMoodsInRange(userId: Long, fromMillis: Long, toMillis: Long): Flow<List<MoodRecordEntity>> =
        moodDao.observeMoodsInRange(userId, fromMillis, toMillis)

    companion object {
        @Volatile
        private var INSTANCE: MindSleepRepository? = null

        fun getInstance(context: Context): MindSleepRepository {
            return INSTANCE ?: synchronized(this) {
                val db = MindSleepDatabase.getInstance(context)
                val prefs = UserPreferences(context)
                val instance = MindSleepRepository(
                    userDao = db.userDao(),
                    sleepDao = db.sleepDao(),
                    moodDao = db.moodDao(),
                    userPreferences = prefs
                )
                INSTANCE = instance
                instance
            }
        }
    }
}


