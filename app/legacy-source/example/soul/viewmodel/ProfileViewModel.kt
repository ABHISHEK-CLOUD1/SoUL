package com.example.soul.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.soul.data.model.UserProfile
import com.example.soul.data.prefs.PreferencesManager
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)

    val userProfile = prefs.userProfileFlow

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            prefs.saveUserProfile(profile)
        }
    }

    fun updateWeight(weightKg: Float) {
        viewModelScope.launch {
            val current = prefs.userProfileFlow
            // We read current and update just the weight field
        }
    }

    fun updateApiKey(key: String) {
        viewModelScope.launch {
            val profiles = prefs.userProfileFlow
        }
    }
}
