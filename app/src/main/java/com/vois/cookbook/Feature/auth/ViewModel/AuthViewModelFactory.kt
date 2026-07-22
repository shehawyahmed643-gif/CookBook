package com.vois.cookbook.Feature.auth.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vois.cookbook.Feature.auth.DataStore.UserSession
import com.vois.cookbook.Feature.auth.repo.AuthRepository

class AuthViewModelFactory( // عملته عشان ال view model بتحتاج constructor به parameters
    private val repository: AuthRepository,
    private val userSession: UserSession
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            AuthViewModel(repository, userSession) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
