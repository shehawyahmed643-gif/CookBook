package com.vois.cookbook.Feature.auth.DataStore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
//يحفظ ويقرا بيانات المستخدم
val Context.dataStore by preferencesDataStore(name = "user_session")

data class SessionInfo(   //يجمع بيانات الجلسه
    val isLoggedIn: Boolean = false,
    val userEmail: String = "",
    val userName: String = ""
)

class UserSession(private val context: Context) {  //الللي بتتعامل مع الdata store (قراءه وكتابه وحذف)

    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_EMAIL   = stringPreferencesKey("user_email")
        val USER_NAME    = stringPreferencesKey("user_name")
    }

    val sessionInfo: Flow<SessionInfo> = context.dataStore.data //يعرض حاله الجلسه ويحدث اي شاشه عند حدوث تغيير
        .map { prefs ->
            SessionInfo(
                isLoggedIn = prefs[IS_LOGGED_IN] ?: false,
                userEmail = prefs[USER_EMAIL] ?: "",
                userName = prefs[USER_NAME] ?: ""
            )
        }

    val userName: Flow<String> = sessionInfo.map { it.userName }

    suspend fun saveSession(email: String, name: String = "") { //تستدعي بعد نجاح تسجيل الدخول لحفظ البيانات المستخدم
        context.dataStore.edit {
            it[IS_LOGGED_IN] = true
            it[USER_EMAIL]   = email
            it[USER_NAME]    = name
        }
    }

    suspend fun clearSession() { // دي معموله عشان تسجيل الخروج لمسح البيانات
        context.dataStore.edit { it.clear() }
    }
}
