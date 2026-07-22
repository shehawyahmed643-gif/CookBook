package com.vois.cookbook.Feature.Profile.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vois.cookbook.Feature.Profile.ViewModel.ProfileViewModel
import com.vois.cookbook.ui.theme.*

@Composable
fun EditProfileRoute(
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val updateStatus by viewModel.updateStatus.collectAsStateWithLifecycle()

    var nameText by remember(userName) { mutableStateOf(userName) }

    // مراقبة حالة التحديث للرجوع للخلف عند النجاح
    LaunchedEffect(updateStatus) {
        if (updateStatus is ProfileViewModel.UpdateStatus.Success) {
            viewModel.resetUpdateStatus()
            onBack()
        }
    }

    EditProfileScreen(
        currentName = nameText,
        userEmail = viewModel.userEmail,
        onNameChange = { nameText = it },
        onSave = { viewModel.updateProfile(nameText) },
        onBack = onBack,
        isLoading = updateStatus is ProfileViewModel.UpdateStatus.Loading,
        errorMessage = (updateStatus as? ProfileViewModel.UpdateStatus.Error)?.message
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    currentName: String,
    userEmail: String,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?
) {
    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            // قسم الصورة الشخصية مع أيقونة الكاميرا
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(BrandAvatar),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (currentName.isNotEmpty()) currentName.take(1).uppercase() else "C",
                        color = BrandDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp
                    )
                }
                
                // أيقونة الكاميرا كـ Badge
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = Brand,
                    shadowElevation = 4.dp
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Change Photo",
                        tint = Color.White,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            TextButton(onClick = { /* تغيير الصورة */ }) {
                Text("Change photo", color = Brand, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // حقل الاسم
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Full name", color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = currentName,
                    onValueChange = onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Brand,
                        unfocusedBorderColor = DarkOutline,
                        cursorColor = Brand
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // حقل الإيميل (معطل كما في التصميم)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Email", color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = userEmail,
                    onValueChange = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray) },
                    trailingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.Gray,
                        disabledBorderColor = DarkOutline,
                        disabledLeadingIconColor = Color.Gray,
                        disabledTrailingIconColor = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Email can't be changed", color = Color.Gray, fontSize = 12.sp)
            }

            if (errorMessage != null) {
                Text(text = errorMessage, color = Color.Red, modifier = Modifier.padding(vertical = 8.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            // زر الحفظ
            Button(
                onClick = onSave,
                enabled = !isLoading && currentName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Brand)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Save changes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            TextButton(onClick = onBack, modifier = Modifier.padding(vertical = 8.dp)) {
                Text("Cancel", color = Color.White)
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
