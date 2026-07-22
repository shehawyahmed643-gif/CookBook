package com.vois.cookbook.Feature.Profile.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.vois.cookbook.Feature.Profile.data.SettingsDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProfileViewModel(private val settings: SettingsDataStore) : ViewModel() {

    val isDarkMode: StateFlow<Boolean> = settings.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val notificationsEnabled: StateFlow<Boolean> = settings.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private val auth = FirebaseAuth.getInstance()
    private val currentUser = auth.currentUser

    // Use a StateFlow for user info to reflect updates immediately
    private val _userName = MutableStateFlow(currentUser?.displayName ?: currentUser?.email?.substringBefore("@") ?: "Guest")
    val userName: StateFlow<String> = _userName.asStateFlow()

    val userEmail: String = currentUser?.email ?: ""

    private val _updateStatus = MutableStateFlow<UpdateStatus>(UpdateStatus.Idle)
    val updateStatus: StateFlow<UpdateStatus> = _updateStatus.asStateFlow()

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settings.setDarkMode(enabled)
        }
    }

    fun setNotifications(enabled: Boolean) {
        viewModelScope.launch {
            settings.setNotifications(enabled)
        }
    }

    fun updateProfile(newName: String) {
        viewModelScope.launch {
            _updateStatus.value = UpdateStatus.Loading
            try {
                val profileUpdates = userProfileChangeRequest {
                    displayName = newName
                }
                currentUser?.updateProfile(profileUpdates)?.await()
                _userName.value = newName
                _updateStatus.value = UpdateStatus.Success
            } catch (e: Exception) {
                _updateStatus.value = UpdateStatus.Error(e.message ?: "Update failed")
            }
        }
    }

    fun resetUpdateStatus() {
        _updateStatus.value = UpdateStatus.Idle
    }

    fun logout() {
        auth.signOut()
    }

    sealed class UpdateStatus {
        object Idle : UpdateStatus()
        object Loading : UpdateStatus()
        object Success : UpdateStatus()
        data class Error(val message: String) : UpdateStatus()
    }
}
