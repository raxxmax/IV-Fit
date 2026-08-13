package com.example.ivfit.data.repository

import com.example.ivfit.data.local.dao.UserDao
import com.example.ivfit.data.local.entity.UserProfile
import com.example.ivfit.data.local.entity.WeightHistory
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    
    fun getProfilesForUser(firebaseUserId: String): Flow<List<UserProfile>> {
        return userDao.getProfilesForUser(firebaseUserId)
    }
    
    suspend fun getProfileById(profileId: Int): UserProfile? {
        return userDao.getProfileById(profileId)
    }
    
    suspend fun createProfile(profile: UserProfile): Long {
        return userDao.insertProfile(profile)
    }
    
    suspend fun updateProfile(profile: UserProfile) {
        userDao.updateProfile(profile)
    }
    
    suspend fun deleteProfile(profileId: Int) {
        userDao.deleteProfile(profileId)
    }
    
    suspend fun addStatsLog(profileId: Int, weightKg: Float, heightCm: Float) {
        userDao.insertWeightHistory(
            WeightHistory(
                profileId = profileId,
                weightKg = weightKg,
                heightCm = heightCm,
                timestamp = System.currentTimeMillis()
            )
        )
    }
    
    fun getWeightHistory(profileId: Int): Flow<List<WeightHistory>> {
        return userDao.getWeightHistoryForProfile(profileId)
    }
    
    fun getWeightHistoryPastWeek(profileId: Int): Flow<List<WeightHistory>> {
        val pastWeekMillis = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L
        return userDao.getWeightHistoryForProfileSince(profileId, pastWeekMillis)
    }
}
