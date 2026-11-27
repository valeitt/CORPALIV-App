package com.example.corpaliv.data.remote

data class IndicadorDto(
    val codigo: String? = null,
    val nombre: String? = null,
    val serie: List<IndicadorSerieDto>? = null
)

data class IndicadorSerieDto(
    val fecha: String? = null,
    val valor: Double = 0.0
)
