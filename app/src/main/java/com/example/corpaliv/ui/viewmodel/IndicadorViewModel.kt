package com.example.corpaliv.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.remote.IndicadorRepository
import kotlinx.coroutines.launch

class IndicadorViewModel : ViewModel() {

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var nombre by mutableStateOf("")
        private set

    var valor by mutableStateOf(0.0)
        private set

    var fecha by mutableStateOf("")
        private set

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                val indicador = IndicadorRepository.dolar()
                nombre = indicador.nombre.orEmpty()
                valor = indicador.serie?.firstOrNull()?.valor ?: 0.0
                fecha = indicador.serie?.firstOrNull()?.fecha
                    ?.substringBefore("T")
                    .orEmpty()
            } catch (e: Exception) {
                error = "No se pudo consultar mindicador.cl. Revisa tu conexión a internet."
            } finally {
                cargando = false
            }
        }
    }
}
