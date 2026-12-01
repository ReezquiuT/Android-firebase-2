package com.reezquiut.androidfirebase.utils

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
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

    suspend fun signInAnonymously(): AuthRes<FirebaseUser> = runAuth {
        auth.signInAnonymously().await().user ?: error("Sin usuario")
    }

    suspend fun createUserWithEmailAndPassword(email: String, password: String): AuthRes<FirebaseUser> =
        runAuth {
            auth.createUserWithEmailAndPassword(email, password).await().user ?: error("Sin usuario")
        }

    suspend fun signInWithEmailAndPassword(email: String, password: String): AuthRes<FirebaseUser> =
        runAuth {
            auth.signInWithEmailAndPassword(email, password).await().user ?: error("Sin usuario")
        }

    suspend fun resetPassword(email: String): AuthRes<Unit> = runAuth {
        auth.sendPasswordResetEmail(email).await()
    }

    fun signOut() {
        auth.signOut()
    }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    /** Ejecuta una operación de Firebase y convierte cualquier error en un mensaje en español. */
    private suspend fun <T> runAuth(block: suspend () -> T): AuthRes<T> {
        return try {
            AuthRes.Success(block())
        } catch (e: Exception) {
            AuthRes.Error(e.toSpanishMessage())
        }
    }

    private fun Exception.toSpanishMessage(): String = when (this) {
        is FirebaseAuthWeakPasswordException -> "La contraseña debe tener al menos 6 caracteres"
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese correo"
        is FirebaseAuthInvalidUserException -> "No existe una cuenta con ese correo o está deshabilitada"
        is FirebaseAuthInvalidCredentialsException -> "El correo o la contraseña no son correctos"
        is FirebaseNetworkException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo"
        is FirebaseAuthException ->
            if (errorCode == "ERROR_OPERATION_NOT_ALLOWED") {
                "Este método de inicio de sesión no está habilitado en Firebase"
            } else {
                message ?: "Ocurrió un error inesperado"
            }
        else -> message ?: "Ocurrió un error inesperado"
    }
}
