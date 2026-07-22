package com.vois.cookbook.data.remote.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton providing the Retrofit API instance.
 * Using lazy initialization to ensure it's only created when needed.
 */
object RetrofitClient {
    private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

    val api: MealApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MealApiService::class.java)
    }
}
//RetrofitClient هو Singleton مسؤول عن إعداد وتهيئة Retrofit مرة واحدة داخل التطبيق، من خلال تحديد عنوان الـ API الأساسي (Base URL)، وإضافة GsonConverterFactory لتحويل JSON إلى كائنات Kotlin، ثم إنشاء نسخة من MealApiService لاستخدامها في تنفيذ طلبات الشبكة
// عملناه علشان ننشئ ونهيئ Retrofit مرة واحدة فقط، ونوفر نسخة جاهزة من MealApiService لإرسال الـ API Requests."