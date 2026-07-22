package com.vois.cookbook.Feature.Profile.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vois.cookbook.Feature.Profile.data.SettingsDataStore

class ProfileViewModelFactory(
    private val settings: SettingsDataStore
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(settings) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
