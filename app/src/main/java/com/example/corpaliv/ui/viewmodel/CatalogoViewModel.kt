package com.example.corpaliv.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.remote.CorpalivRepository
import com.example.corpaliv.data.remote.HistoriaDto
import com.example.corpaliv.data.remote.ProductoDto
import kotlinx.coroutines.launch

class CatalogoViewModel : ViewModel() {

    var productos = mutableStateListOf<ProductoDto>()
        private set

    var historias = mutableStateListOf<HistoriaDto>()
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                productos.clear()
                productos.addAll(CorpalivRepository.productos())
                historias.clear()
                historias.addAll(CorpalivRepository.historias())
            } catch (e: Exception) {
                error = "No se pudo cargar el catálogo. Verifica Docker en localhost:8080."
            } finally {
                cargando = false
            }
        }
    }
}
