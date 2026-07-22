package com.vois.cookbook.Feature.Splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.*
import com.vois.cookbook.R
import com.vois.cookbook.ui.theme.Brand
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onTimeout: () -> Unit,
) {
    // تحميل ملف الـ Lottie
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.cook)
    )

    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
    )

    // خاصية ديناميكية لتغيير أي لون خلفية داخل الـ JSON للون البراند (لإخفاء المربع الأبيض)
    val dynamicProperties = rememberLottieDynamicProperties(
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = Brand.toArgb(),
            keyPath = arrayOf("**", "background", "**")
        ),
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = Brand.toArgb(),
            keyPath = arrayOf("**", "bg", "**")
        )
    )

    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brand), // لون الخلفية الأساسي
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LottieAnimation(
                composition = composition,
                progress = { progress },
                dynamicProperties = dynamicProperties, // تطبيق الخصائص لإزالة المربع الأبيض
                modifier = Modifier.size(250.dp),
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "CookBook",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Cook something delicious",
                color = Color(0xFF9FE1CB),
                fontSize = 14.sp,
            )
        }
    }
}
