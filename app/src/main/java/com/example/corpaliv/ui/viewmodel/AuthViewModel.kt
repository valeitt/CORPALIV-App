package com.example.corpaliv.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.local.SessionManager
import com.example.corpaliv.data.remote.CorpalivRepository
import com.example.corpaliv.data.remote.TokenProvider
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val session = SessionManager(application)

    init {
        TokenProvider.token = session.token
    }

    var correo by mutableStateOf("")
        private set

    var clave by mutableStateOf("")
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var token by mutableStateOf(session.token.orEmpty())
        private set

    var rol by mutableStateOf(session.rol.orEmpty())
        private set

    var emailSesion by mutableStateOf(session.email.orEmpty())
        private set

    var validando by mutableStateOf(false)
        private set

    var validacion by mutableStateOf<String?>(null)
        private set

    val sesionIniciada: Boolean
        get() = token.isNotBlank()

    val esAdmin: Boolean
        get() = rol.equals("ADMIN", ignoreCase = true)

    fun actualizarCorreo(valor: String) {
        correo = valor
        error = null
    }

    fun actualizarClave(valor: String) {
        clave = valor
        error = null
    }

    fun iniciarSesion(onExito: () -> Unit = {}) {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                val respuesta = CorpalivRepository.login(correo.trim(), clave)
                if (respuesta.status == "ok" && !respuesta.token.isNullOrBlank()) {
                    val rolObtenido = respuesta.role.orEmpty()
                    session.guardar(respuesta.token, rolObtenido, correo.trim())
                    TokenProvider.token = respuesta.token

                    token = respuesta.token
                    rol = rolObtenido
                    emailSesion = correo.trim()
                    clave = ""

                    onExito()
                } else {
                    error = "Correo o contraseña incorrectos."
                }
            } catch (e: Exception) {
                error = "No se pudo conectar con el servidor. Verifica Docker en localhost:8080."
            } finally {
                cargando = false
            }
        }
    }

    fun validarToken() {
        viewModelScope.launch {
            validando = true
            validacion = null
            try {
                val contactos = CorpalivRepository.listarContactos()
                validacion = if (sesionIniciada) {
                    "Token válido. El servidor devolvió ${contactos.size} contacto(s) protegido(s)."
                } else {
                    "No hay sesión iniciada."
                }
            } catch (e: HttpException) {
                validacion = if (e.code() == 401) {
                    "Token inválido o expirado (401). Vuelve a iniciar sesión."
                } else {
                    "Error del servidor: HTTP ${e.code()}."
                }
            } catch (e: Exception) {
                validacion = "No se pudo validar. Verifica Docker en localhost:8080."
            } finally {
                validando = false
            }
        }
    }

    fun cerrarSesion() {
        session.limpiar()
        TokenProvider.token = null
        token = ""
        rol = ""
        emailSesion = ""
        correo = ""
        clave = ""
        error = null
        validacion = null
        validando = false
    }
}
