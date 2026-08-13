package com.example.ivfit.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ivfit.data.local.entity.UserProfile
import com.example.ivfit.data.local.entity.WeightHistory
import com.example.ivfit.data.repository.UserRepository
import com.example.ivfit.utils.BmiCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val userRepository: UserRepository,
    private val firebaseUserId: String
) : ViewModel() {

    private val _profiles = MutableStateFlow<List<UserProfile>>(emptyList())
    val profiles: StateFlow<List<UserProfile>> = _profiles.asStateFlow()

    private val _selectedProfile = MutableStateFlow<UserProfile?>(null)
    val selectedProfile: StateFlow<UserProfile?> = _selectedProfile.asStateFlow()

    private val _weightHistory = MutableStateFlow<List<WeightHistory>>(emptyList())
    val weightHistory: StateFlow<List<WeightHistory>> = _weightHistory.asStateFlow()
    
    private val _bmi = MutableStateFlow(0f)
    val bmi: StateFlow<Float> = _bmi.asStateFlow()
    
    private val _bmiCategory = MutableStateFlow("")
    val bmiCategory: StateFlow<String> = _bmiCategory.asStateFlow()

    init {
        loadProfiles()
    }

    private fun loadProfiles() {
        viewModelScope.launch {
            userRepository.getProfilesForUser(firebaseUserId).collect { profilesList ->
                _profiles.value = profilesList
                if (profilesList.isNotEmpty() && _selectedProfile.value == null) {
                    selectProfile(profilesList.first())
                } else if (_selectedProfile.value != null) {
                    // Update selected profile data if it was modified
                    val updatedProfile = profilesList.find { it.id == _selectedProfile.value?.id }
                    if (updatedProfile != null) {
                        selectProfile(updatedProfile)
                    } else {
                        selectProfile(profilesList.firstOrNull())
                    }
                }
            }
        }
    }

    fun selectProfile(profile: UserProfile?) {
        _selectedProfile.value = profile
        if (profile != null) {
            val calculatedBmi = BmiCalculator.calculateBmi(profile.weightKg, profile.heightCm)
            _bmi.value = calculatedBmi
            _bmiCategory.value = BmiCalculator.getBmiCategory(calculatedBmi)
            loadWeightHistory(profile.id)
        } else {
            _bmi.value = 0f
            _bmiCategory.value = ""
            _weightHistory.value = emptyList()
        }
    }

    private fun loadWeightHistory(profileId: Int) {
        viewModelScope.launch {
            userRepository.getWeightHistoryPastWeek(profileId).collect { history ->
                _weightHistory.value = history
            }
        }
    }
}
