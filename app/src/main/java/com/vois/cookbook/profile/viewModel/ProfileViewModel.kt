package com.vois.cookbook.profile.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.vois.cookbook.profile.data.SettingsDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ProfileViewModel manages settings and user session state.
 *
 * DataStore Flow -> StateFlow via stateIn:
 * We use stateIn to convert the cold Flows from DataStore into hot StateFlows.
 * This ensures that the UI always has access to the current value, even after configuration changes,
 * and avoids restarting the DataStore collection every time the screen is recomposed.
 * WhileSubscribed(5000) keeps the flow active for a short period after the last observer disconnects.
 */
class ProfileViewModel(private val settings: SettingsDataStore) : ViewModel() {

    // Settings are persistent because DataStore is backed by a local file.
    // Changes are committed asynchronously and survive app restarts.
    val isDarkMode: StateFlow<Boolean> = settings.isDarkMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val notificationsEnabled: StateFlow<Boolean> = settings.notificationsEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    // Current user info from Firebase. Fallbacks used for missing display names.
    private val currentUser = FirebaseAuth.getInstance().currentUser
    val userName: String = currentUser?.displayName ?: currentUser?.email?.substringBefore("@") ?: "Guest"
    val userEmail: String = currentUser?.email ?: ""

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

    fun logout() {
        FirebaseAuth.getInstance().signOut()
    }
}
