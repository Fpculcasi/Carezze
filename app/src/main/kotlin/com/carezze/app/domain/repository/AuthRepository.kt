package com.fpculcasi.carezze.domain.repository

import com.fpculcasi.carezze.domain.model.User
import kotlinx.coroutines.flow.Flow

// Contratto unico di autenticazione (12 operazioni coese): non si spezza senza guadagno
@Suppress("TooManyFunctions")
interface AuthRepository {
    val currentUser: User?

    fun observeAuthState(): Flow<User?>

    suspend fun signInAnonymously(): Result<User>

    suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<User>

    suspend fun createUserWithEmail(
        email: String,
        password: String,
    ): Result<User>

    suspend fun linkWithEmail(
        email: String,
        password: String,
    ): Result<User>

    suspend fun signInWithGoogle(idToken: String): Result<User>

    suspend fun linkWithGoogle(idToken: String): Result<User>

    suspend fun signOut()

    suspend fun sendPasswordResetEmail(email: String): Result<Unit>

    suspend fun deleteAccount(): Result<Unit>

    suspend fun sendEmailVerification(): Result<Unit>

    suspend fun reloadUser(): Result<Unit>
}
