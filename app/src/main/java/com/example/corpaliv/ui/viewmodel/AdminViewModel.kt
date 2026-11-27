package com.example.corpaliv.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.remote.ContactoResponse
import com.example.corpaliv.data.remote.CorpalivRepository
import com.example.corpaliv.data.remote.SolicitudResponse
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AdminViewModel : ViewModel() {

    var contactos = mutableStateListOf<ContactoResponse>()
        private set

    var solicitudes = mutableStateListOf<SolicitudResponse>()
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var actualizandoId by mutableStateOf<Long?>(null)
        private set

    var accionError by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                contactos.clear()
                contactos.addAll(CorpalivRepository.listarContactos())
                solicitudes.clear()
                solicitudes.addAll(CorpalivRepository.listarSolicitudes())
            } catch (e: HttpException) {
                error = if (e.code() == 401) {
                    "Tu sesión expiró. Cierra sesión y vuelve a iniciarla."
                } else {
                    "Error del servidor: HTTP ${e.code()}."
                }
            } catch (e: Exception) {
                error = "No se pudieron cargar los datos protegidos. Verifica Docker en localhost:8080."
            } finally {
                cargando = false
            }
        }
    }

    fun estadosSiguientes(estado: String?): List<String> = when (estado) {
        "RECIBIDA" -> listOf("EN_REVISION", "DESCARTADO")
        "EN_REVISION" -> listOf("ACEPTADA", "DESCARTADO")
        else -> emptyList()
    }

    fun cambiarEstado(id: Long, estado: String) {
        viewModelScope.launch {
            actualizandoId = id
            accionError = null
            try {
                val actualizada = CorpalivRepository.cambiarEstadoSolicitud(id, estado)
                val indice = solicitudes.indexOfFirst { it.id == id }
                if (indice >= 0) {
                    solicitudes[indice] = actualizada
                }
            } catch (e: HttpException) {
                accionError = when (e.code()) {
                    401 -> "Sesión expirada. Vuelve a iniciar sesión."
                    400 -> "Transición de estado no permitida."
                    else -> "Error del servidor: HTTP ${e.code()}."
                }
            } catch (e: Exception) {
                accionError = "No se pudo actualizar. Verifica Docker en localhost:8080."
            } finally {
                actualizandoId = null
            }
        }
    }
}
