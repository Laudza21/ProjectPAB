package com.example.projectpab.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Long): UserEntity?
}

@Dao
interface SleepDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: SleepRecordEntity)

    @Query("DELETE FROM sleep_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM sleep_records WHERE userId = :userId ORDER BY createdAt DESC LIMIT 1")
    fun observeLastSleep(userId: Long): Flow<SleepRecordEntity?>

    @Query(
        """
        SELECT * FROM sleep_records
        WHERE userId = :userId AND endTimeMillis BETWEEN :fromMillis AND :toMillis
        ORDER BY endTimeMillis ASC
        """
    )
    fun observeSleepsInRange(userId: Long, fromMillis: Long, toMillis: Long): Flow<List<SleepRecordEntity>>
}

@Dao
interface MoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: MoodRecordEntity)

    @Query(
        """
        SELECT * FROM mood_records
        WHERE userId = :userId AND timestampMillis BETWEEN :fromMillis AND :toMillis
        ORDER BY timestampMillis ASC
        """
    )
    fun observeMoodsInRange(userId: Long, fromMillis: Long, toMillis: Long): Flow<List<MoodRecordEntity>>

    @Query(
        """
        SELECT * FROM mood_records
        WHERE userId = :userId
        ORDER BY timestampMillis DESC
        LIMIT 1
        """
    )
    fun observeLatestMood(userId: Long): Flow<MoodRecordEntity?>
}


