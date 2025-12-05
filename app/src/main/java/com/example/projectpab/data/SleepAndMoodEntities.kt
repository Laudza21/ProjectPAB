package com.example.projectpab.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan data user.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val password: String, // In production, use hashed password
    val fullName: String,
    val email: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Entity untuk menyimpan data tidur.
 * UPDATED: Sekarang ada userId untuk memisahkan data per user
 *
 * - userId: Foreign key ke users table
 * - startTimeMillis & endTimeMillis: waktu dalam millis (UTC) untuk memudahkan perhitungan durasi.
 * - sleepQuality: String ("Tidur Nyenyak", "Tidur Kurang Nyenyak", "Tidur Tidak Nyenyak")
 * - moodLevel: 1-5 (mood saat bangun tidur)
 * - sleepScore: 0-100 (dihitung otomatis dari durasi + kualitas).
 * - note: catatan opsional.
 */
@Entity(
    tableName = "sleep_records",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class SleepRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long, // Foreign key
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val sleepQuality: String, // "Tidur Nyenyak", "Tidur Kurang Nyenyak", "Tidur Tidak Nyenyak"
    val moodLevel: Int, // 1-5 (mood saat bangun tidur)
    val sleepScore: Int,
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis() // Timestamp saat data dibuat
)

/**
 * Entity untuk menyimpan data mood harian - DEPRECATED
 * Mood sekarang disimpan di SleepRecordEntity
 * Table ini masih ada untuk backward compatibility
 */
@Entity(
    tableName = "mood_records",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class MoodRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long, // Foreign key
    val timestampMillis: Long,
    val moodLevel: Int,
    val intensity: Float,
    val note: String? = null
)


