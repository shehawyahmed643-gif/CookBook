package com.vois.cookbook.Feature.auth.repo

interface AuthRepository { //بيحدد العمليات المطلوبه بدون تنفيذ
    suspend fun signUp(email: String, password: String): Result<String>
    suspend fun signIn(email: String, password: String): Result<String>
    suspend fun resetPassword(email: String): Result<Unit>
}
