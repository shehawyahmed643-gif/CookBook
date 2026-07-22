package com.vois.cookbook.Feature.auth.repo

import com.google.firebase.auth.FirebaseAuth
import com.vois.cookbook.Feature.auth.DataStore.UserSession
import kotlinx.coroutines.tasks.await
//ينفذ العمليات فعليا باستخدام firebase and api الخ
class AuthRepositoryImpl(private val userSession: UserSession) : AuthRepository {

    private val auth = FirebaseAuth.getInstance()


    override suspend fun signUp(email: String, password: String): Result<String> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.sendEmailVerification()?.await()
            Result.success(email)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signIn(email: String, password: String): Result<String> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            Result.success(email)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
