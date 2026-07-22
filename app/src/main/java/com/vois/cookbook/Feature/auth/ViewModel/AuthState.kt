package com.vois.cookbook.Feature.auth.ViewModel
//حالات الشاشه
sealed interface AuthState {
    object Idle : AuthState
    object Loading : AuthState
    object Success : AuthState
    object SignUpSuccess : AuthState
    object EmailSent : AuthState
    object EmailNotVerified : AuthState
    data class Error(val message: String) : AuthState
}
