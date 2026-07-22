package com.vois.cookbook.Feature.auth.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.vois.cookbook.Feature.auth.DataStore.UserSession
import com.vois.cookbook.Feature.auth.repo.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel( // بيستقبل الاحداث ثم يتحقق ويستدعيهاوينادي ال repo
    private val repository: AuthRepository,
    private val userSession: UserSession,
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()//ارسال حاله الشاشه الان

    fun signIn(email: String, password: String) {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()

        if (trimmedEmail.isBlank() || trimmedPassword.isBlank()) {
            _authState.value = AuthState.Error("برجاء إدخال البريد الإلكتروني وكلمة المرور")
            return
        }
        
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.signIn(trimmedEmail, trimmedPassword)
            
            if (result.isSuccess) {
                val user = FirebaseAuth.getInstance().currentUser
                if (user != null) {
                    val name = user.displayName ?: trimmedEmail.substringBefore("@")
                    // حفظ الجلسة أولاً
                    userSession.saveSession(email = trimmedEmail, name = name)
                    // ثم إرسال حالة النجاح
                    _authState.value = AuthState.Success
                } else {
                    _authState.value = AuthState.Error("لم يتم العثور على المستخدم")
                }
            } else {
                // استخراج رسالة الخطأ من Firebase
                val error = result.exceptionOrNull()?.localizedMessage ?: "خطأ في تسجيل الدخول"
                _authState.value = AuthState.Error(error)
            }
        }
    }

    fun signUp(email: String, password: String, confirmPassword: String) {
        if (email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            _authState.value = AuthState.Error("برجاء ملء جميع الحقول")
            return
        }
        if (password != confirmPassword) {
            _authState.value = AuthState.Error("كلمات المرور غير متطابقة")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.signUp(email.trim(), password.trim())
            if (result.isSuccess) {
                _authState.value = AuthState.SignUpSuccess
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.localizedMessage ?: "فشل إنشاء الحساب"
                )
            }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _authState.value = AuthState.Error("برجاء إدخال البريد الإلكتروني أولاً")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.resetPassword(email.trim())
            if (result.isSuccess) {
                _authState.value = AuthState.EmailSent
            } else {
                _authState.value = AuthState.Error("فشل إرسال رابط الاستعادة")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
