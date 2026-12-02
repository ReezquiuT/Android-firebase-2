package com.reezquiut.androidfirebase.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.reezquiut.androidfirebase.R
import com.reezquiut.androidfirebase.utils.AnalyticsManager
import com.reezquiut.androidfirebase.utils.AuthManager
import com.reezquiut.androidfirebase.utils.AuthRes
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    analytics: AnalyticsManager,
    auth: AuthManager,
    onLoginSuccess: () -> Unit,
    onSignUpClick: () -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var isGoogleLoading by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun signInAsGuest() {
        analytics.logButtonClicked("continuar_como_invitado")
        isLoading = true
        scope.launch {
            when (val result = auth.signInAnonymously()) {
                is AuthRes.Success -> onLoginSuccess()
                is AuthRes.Error -> {
                    analytics.logError("Inicio anónimo: ${result.errorMessage}")
                    Toast.makeText(context, "No se pudo entrar como invitado", Toast.LENGTH_LONG).show()
                }
            }
            isLoading = false
        }
    }

    fun signInWithGoogle() {
        analytics.logButtonClicked("continuar_con_google")
        isLoading = true
        isGoogleLoading = true
        scope.launch {
            when (val result = auth.signInWithGoogle(context)) {
                is AuthRes.Success -> onLoginSuccess()
                is AuthRes.Error -> {
                    analytics.logError("Inicio con Google: ${result.errorMessage}")
                    Toast.makeText(context, result.errorMessage, Toast.LENGTH_LONG).show()
                }
            }
            isLoading = false
            isGoogleLoading = false
        }
    }

    fun signInWithEmail() {
        analytics.logButtonClicked("iniciar_sesion")
        if (email.isBlank() || password.isEmpty()) {
            Toast.makeText(context, "Escribe tu correo y tu contraseña", Toast.LENGTH_SHORT).show()
            return
        }
        isLoading = true
        scope.launch {
            when (val result = auth.signInWithEmailAndPassword(email.trim(), password)) {
                is AuthRes.Success -> onLoginSuccess()
                is AuthRes.Error -> {
                    analytics.logError("Inicio con correo: ${result.errorMessage}")
                    Toast.makeText(context, result.errorMessage, Toast.LENGTH_LONG).show()
                }
            }
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Firebase Android", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { signInWithEmail() },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Iniciar sesión")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = {
            analytics.logButtonClicked("olvide_contrasena")
            onForgotPasswordClick()
        }) {
            Text("¿Olvidaste tu contraseña?")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "──────  o  ──────", color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { signInAsGuest() },
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF363636),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isLoading && !isGoogleLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Continuar como invitado")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { signInWithGoogle() },
            enabled = !isLoading,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isGoogleLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.ic_google),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text("Continuar con Google")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = {
            analytics.logButtonClicked("registrarse")
            onSignUpClick()
        }) {
            Text("¿No tienes una cuenta? Regístrate")
        }
    }
}
