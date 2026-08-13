package com.example.ivfit.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "weight_history",
    foreignKeys = [
        ForeignKey(
            entity = UserProfile::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class WeightHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileId: Int,
    val weightKg: Float,
    val heightCm: Float,
    val timestamp: Long // System.currentTimeMillis()
)
