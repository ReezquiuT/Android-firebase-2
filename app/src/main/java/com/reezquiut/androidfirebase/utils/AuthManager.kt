package com.reezquiut.androidfirebase.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

/** Resultado de una operación de autenticación. */
sealed class AuthRes<out T> {
    data class Success<T>(val data: T) : AuthRes<T>()
    data class Error(val errorMessage: String) : AuthRes<Nothing>()
}

/**
 * Centraliza las operaciones con Firebase Authentication.
 */
class AuthManager {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    suspend fun signInAnonymously(): AuthRes<FirebaseUser> {
        return try {
            val user = auth.signInAnonymously().await().user
                ?: return AuthRes.Error("No se pudo iniciar sesión")
            AuthRes.Success(user)
        } catch (e: Exception) {
            AuthRes.Error(e.message ?: "No se pudo iniciar sesión")
        }
    }

    fun signOut() {
        auth.signOut()
    }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser
}
