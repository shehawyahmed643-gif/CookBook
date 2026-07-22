package com.vois.cookbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vois.cookbook.Feature.Profile.ViewModel.ProfileViewModel
import com.vois.cookbook.Feature.Profile.ViewModel.ProfileViewModelFactory
import com.vois.cookbook.Feature.Profile.data.SettingsDataStore
import com.vois.cookbook.Feature.nav.CookBookApp
import com.vois.cookbook.ui.theme.CookBookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            // نقوم بتعريف SettingsDataStore هنا للتحكم في الثيم على مستوى التطبيق
            val settingsDataStore = SettingsDataStore(applicationContext)
            val profileViewModel: ProfileViewModel = viewModel(
                factory = ProfileViewModelFactory(settingsDataStore)
            )
            
            // مراقبة حالة الـ Dark Mode من الـ DataStore
            val isDarkMode by profileViewModel.isDarkMode.collectAsStateWithLifecycle()

            CookBookTheme(darkTheme = isDarkMode) {
                CookBookApp()
            }
        }
    }
}
