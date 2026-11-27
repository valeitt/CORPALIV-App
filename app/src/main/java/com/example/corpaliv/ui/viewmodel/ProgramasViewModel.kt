package com.example.corpaliv.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.remote.CorpalivRepository
import com.example.corpaliv.data.remote.ProgramaDto
import kotlinx.coroutines.launch

class ProgramasViewModel : ViewModel() {

    var programas = mutableStateListOf<ProgramaDto>()
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun cargar(busqueda: String? = null) {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                val lista = CorpalivRepository.programas(busqueda)
                programas.clear()
                programas.addAll(lista)
            } catch (e: Exception) {
                error = "No se pudieron cargar los programas. " +
                        "Verifica que Docker esté corriendo en localhost:8080."
            } finally {
                cargando = false
            }
        }
    }
}
