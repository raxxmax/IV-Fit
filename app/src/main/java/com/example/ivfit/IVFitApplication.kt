package com.example.ivfit

import android.app.Application
import com.example.ivfit.data.local.AppDatabase
import com.example.ivfit.data.repository.AuthRepository
import com.example.ivfit.data.repository.UserRepository

class IVFitApplication : Application() {
    
    val database by lazy { AppDatabase.getDatabase(this) }
    val authRepository by lazy { AuthRepository() }
    val userRepository by lazy { UserRepository(database.userDao()) }
}
