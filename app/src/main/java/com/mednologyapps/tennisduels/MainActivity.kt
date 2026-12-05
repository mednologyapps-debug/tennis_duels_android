package com.mednologyapps.tennisduels

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val session by viewModels<SessionModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF6D28D9))) {
                AccessScreen(session)
            }
        }
    }
}

internal class SessionModel : ViewModel() {
    private val api = TennisApi(BuildConfig.API_BASE_URL)
    private var token: String? = null
    val isConfigured = api.isConfigured
    var profile by mutableStateOf<Profile?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String) = runRequest {
        val newToken = api.login(email.trim(), password)
        try {
            profile = api.profile(newToken)
            token = newToken
        } catch (failure: Exception) {
            if (failure is CancellationException) throw failure
            try {
                api.logout(newToken)
            } catch (cleanup: Exception) {
                if (cleanup is CancellationException) throw cleanup
            }
            throw failure
        }
    }

    fun logout() {
        val activeToken = token ?: return
        runRequest {
            try {
                api.logout(activeToken)
            } catch (failure: ApiError) {
                if (failure.status != 401) throw failure
            }
            token = null
            profile = null
        }
    }

    private fun runRequest(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = null
        viewModelScope.launch {
            try {
                action()
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: ApiError) {
                error = failure.message
            } catch (_: Exception) {
                error = "No pudimos conectar con Tennis Duels. Inténtalo de nuevo."
            } finally {
                busy = false
            }
        }
    }
}

@Composable
private fun AccessScreen(session: SessionModel) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFFEEE5FF), Color(0xFFFFF4F2), Color(0xFFF8F5FF)))
        ).safeDrawingPadding().imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Tennis Duels", style = MaterialTheme.typography.headlineLarge)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    val profile = session.profile
                    if (profile == null) {
                        Text("Inicia sesión", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(
                            value = email, onValueChange = { email = it }, modifier = Modifier.fillMaxWidth(),
                            label = { Text("Correo electrónico") }, singleLine = true, enabled = !session.busy,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                        OutlinedTextField(
                            value = password, onValueChange = { password = it }, modifier = Modifier.fillMaxWidth(),
                            label = { Text("Contraseña") }, singleLine = true, enabled = !session.busy,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        if (!session.isConfigured) {
                            Text("Configura la URL de la API para conectar la app.")
                        }
                        Button(
                            onClick = {
                                session.login(email, password)
                                password = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = session.isConfigured && !session.busy && email.isNotBlank() && password.isNotEmpty()
                        ) { Text(if (session.busy) "Ingresando…" else "Iniciar sesión") }
                    } else {
                        Text("Mi cuenta", style = MaterialTheme.typography.titleLarge)
                        Text(profile.email)
                        Text(if (profile.hasPlayer) "Perfil de jugador activo" else "Perfil de jugador pendiente")
                        Button(
                            onClick = session::logout,
                            enabled = !session.busy,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (session.busy) "Cerrando sesión…" else "Cerrar sesión") }
                    }
                    session.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}
