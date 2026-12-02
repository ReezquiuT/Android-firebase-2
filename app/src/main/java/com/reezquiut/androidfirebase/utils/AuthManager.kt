package com.reezquiut.androidfirebase.utils

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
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

    /**
     * Muestra el selector de cuentas de Google y, con la cuenta elegida,
     * inicia sesión en Firebase. Necesita el contexto de una Activity.
     */
    suspend fun signInWithGoogle(context: Context): AuthRes<FirebaseUser> {
        val webClientId = context.webClientIdOrNull()
            ?: return AuthRes.Error("Falta configurar el inicio de sesión con Google en Firebase")

        val idToken = try {
            val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()
            val credential = CredentialManager.create(context).getCredential(context, request).credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                GoogleIdTokenCredential.createFrom(credential.data).idToken
            } else {
                return AuthRes.Error("No se recibió una cuenta de Google válida")
            }
        } catch (e: GetCredentialCancellationException) {
            return AuthRes.Error("Cancelaste el inicio de sesión con Google")
        } catch (e: NoCredentialException) {
            return AuthRes.Error("No hay cuentas de Google disponibles en este dispositivo")
        } catch (e: GetCredentialException) {
            return AuthRes.Error("No se pudo iniciar sesión con Google")
        }

        return runAuth {
            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(firebaseCredential).await().user ?: error("Sin usuario")
        }
    }

    suspend fun signOut(context: Context) {
        auth.signOut()
        // Olvida la cuenta de Google elegida para que la próxima vez se pueda escoger otra
        runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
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

    /**
     * El plugin de Google Services genera `default_web_client_id` a partir de google-services.json
     * solo cuando el proveedor de Google está activado. Se busca en tiempo de ejecución para que
     * el proyecto compile aunque todavía no esté configurado.
     */
    private fun Context.webClientIdOrNull(): String? {
        val id = resources.getIdentifier("default_web_client_id", "string", packageName)
        return if (id != 0) getString(id) else null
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
