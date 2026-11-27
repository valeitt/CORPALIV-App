package com.example.corpaliv.data.remote

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val status: String? = null,
    val token: String? = null,
    val role: String? = null
)

data class EstadoRequest(
    val estado: String
)

data class ProgramaDto(
    val id: Long = 0,
    val titulo: String? = null,
    val descripcion: String? = null,
    val categoria: String? = null,
    val imagenUrl: String? = null
)

data class ProductoDto(
    val id: Long = 0,
    val nombre: String? = null,
    val descripcion: String? = null,
    val categoria: String? = null,
    val precio: Double = 0.0,
    val imagenUrl: String? = null
)

data class HistoriaDto(
    val id: Long = 0,
    val titulo: String? = null,
    val persona: String? = null,
    val descripcion: String? = null,
    val imagenUrl: String? = null,
    val fecha: String? = null
)

data class ContactoRequest(
    val nombre: String,
    val email: String,
    val asunto: String,
    val mensaje: String
)

data class ContactoResponse(
    val id: Long = 0,
    val nombre: String? = null,
    val email: String? = null,
    val asunto: String? = null,
    val mensaje: String? = null,
    val fecha: String? = null
)

data class SolicitudRequest(
    val nombre: String,
    val email: String,
    val telefono: String = "",
    val organizacion: String = "",
    val tipo: String = "",
    val mensaje: String
)

data class SolicitudResponse(
    val id: Long = 0,
    val nombre: String? = null,
    val email: String? = null,
    val telefono: String? = null,
    val organizacion: String? = null,
    val tipo: String? = null,
    val mensaje: String? = null,
    val estado: String? = null,
    val fecha: String? = null
)
