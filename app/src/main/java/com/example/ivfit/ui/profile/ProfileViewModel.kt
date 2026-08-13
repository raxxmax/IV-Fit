package com.example.ivfit.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ivfit.data.local.entity.UserProfile
import com.example.ivfit.data.repository.UserRepository
import com.example.ivfit.utils.BmiCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val firebaseUserId: String,
    private val profileId: Int? = null // if editing existing profile
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Initial)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    val isNewProfile = profileId == null

    
    var name = MutableStateFlow("")
    var gender = MutableStateFlow("Male")
    var dob = MutableStateFlow<Long?>(null)
    var weight = MutableStateFlow("")
    var height = MutableStateFlow("")
    var isImperial = MutableStateFlow(false)

    init {
        if (profileId != null) {
            loadProfile(profileId)
        }
    }

    private fun loadProfile(id: Int) {
        viewModelScope.launch {
            val profile = userRepository.getProfileById(id)
            if (profile != null) {
                name.value = profile.name
                gender.value = profile.gender
                dob.value = profile.dob
                isImperial.value = profile.isImperial
                
                if (profile.isImperial) {
                    weight.value = String.format("%.1f", BmiCalculator.kgToLbs(profile.weightKg))
                    height.value = String.format("%.1f", BmiCalculator.cmToInches(profile.heightCm))
                } else {
                    weight.value = String.format("%.1f", profile.weightKg)
                    height.value = String.format("%.1f", profile.heightCm)
                }
            }
        }
    }

    fun saveProfile() {
        val w = weight.value.toFloatOrNull()
        val h = height.value.toFloatOrNull()
        
        if (name.value.isBlank() || w == null || h == null || w <= 0 || h <= 0) {
            _uiState.value = ProfileUiState.Error("Please ensure all fields are valid.")
            return
        }

        val weightKg = if (isImperial.value) BmiCalculator.lbsToKg(w) else w
        val heightCm = if (isImperial.value) BmiCalculator.inchesToCm(h) else h
        
        _uiState.value = ProfileUiState.Loading

        viewModelScope.launch {
            try {
                if (profileId == null) {
                    val newProfile = UserProfile(
                        firebaseUserId = firebaseUserId,
                        name = name.value,
                        gender = gender.value,
                        dob = dob.value,
                        heightCm = heightCm,
                        weightKg = weightKg,
                        isImperial = isImperial.value
                    )
                    val insertedId = userRepository.createProfile(newProfile)
                    userRepository.addStatsLog(insertedId.toInt(), weightKg, heightCm)
                } else {
                    val profile = userRepository.getProfileById(profileId)
                    if (profile != null) {
                        val updated = profile.copy(
                            name = name.value,
                            gender = gender.value,
                            dob = dob.value,
                            heightCm = heightCm,
                            weightKg = weightKg,
                            isImperial = isImperial.value
                        )
                        userRepository.updateProfile(updated)
                        // If weight or height changed significantly, add log
                        if (kotlin.math.abs(profile.weightKg - weightKg) > 0.1f || kotlin.math.abs(profile.heightCm - heightCm) > 0.1f) {
                            userRepository.addStatsLog(profileId, weightKg, heightCm)
                        }
                    }
                }
                _uiState.value = ProfileUiState.Success
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error(e.message ?: "Failed to save profile")
            }
        }
    }
    
    fun clearError() {
        if (_uiState.value is ProfileUiState.Error) {
            _uiState.value = ProfileUiState.Initial
        }
    }
}

sealed class ProfileUiState {
    object Initial : ProfileUiState()
    object Loading : ProfileUiState()
    object Success : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}
