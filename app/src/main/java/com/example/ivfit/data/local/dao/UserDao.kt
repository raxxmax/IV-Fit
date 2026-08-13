package com.example.ivfit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.example.ivfit.data.local.entity.UserProfile
import com.example.ivfit.data.local.entity.WeightHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM user_profiles WHERE firebaseUserId = :firebaseUserId")
    fun getProfilesForUser(firebaseUserId: String): Flow<List<UserProfile>>
    
    @Query("SELECT * FROM user_profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfileById(profileId: Int): UserProfile?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile): Long
    
    @Update
    suspend fun updateProfile(profile: UserProfile)

    @Query("DELETE FROM user_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: Int)
    
    // Weight History
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightHistory(weightHistory: WeightHistory)
    
    @Query("SELECT * FROM weight_history WHERE profileId = :profileId ORDER BY timestamp ASC")
    fun getWeightHistoryForProfile(profileId: Int): Flow<List<WeightHistory>>
    
    @Query("SELECT * FROM weight_history WHERE profileId = :profileId AND timestamp >= :sinceTimestamp ORDER BY timestamp ASC")
    fun getWeightHistoryForProfileSince(profileId: Int, sinceTimestamp: Long): Flow<List<WeightHistory>>
}
