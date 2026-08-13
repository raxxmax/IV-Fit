package com.example.ivfit.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firebaseUserId: String, // To distinguish which auth user this profile belongs to
    val name: String,
    val gender: String, // "Male", "Female", "Other"
    val dob: Long? = null, // Date of birth timestamp
    val heightCm: Float, // Stored in cm for consistency
    val weightKg: Float, // Stored in kg for consistency
    val isImperial: Boolean = false // user preference if they prefer LBS and INCHES
)
