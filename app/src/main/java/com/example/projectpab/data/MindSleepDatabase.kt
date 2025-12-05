package com.example.projectpab.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class, SleepRecordEntity::class, MoodRecordEntity::class],
    version = 4, // Changed sleepQuality to String, added moodLevel to sleep
    exportSchema = false
)
abstract class MindSleepDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun sleepDao(): SleepDao
    abstract fun moodDao(): MoodDao

    companion object {
        @Volatile
        private var INSTANCE: MindSleepDatabase? = null

        fun getInstance(context: Context): MindSleepDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MindSleepDatabase::class.java,
                    "mindsleep.db"
                )
                    .fallbackToDestructiveMigration() // Reset database on version change
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}


