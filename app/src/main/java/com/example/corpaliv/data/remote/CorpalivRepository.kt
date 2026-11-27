package com.example.corpaliv.data.remote

object CorpalivRepository {

    suspend fun login(email: String, password: String): LoginResponse =
        RetrofitClient.api.login(LoginRequest(email, password))

    suspend fun programas(q: String? = null): List<ProgramaDto> = RetrofitClient.api.listarProgramas(q)

    suspend fun productos(q: String? = null): List<ProductoDto> = RetrofitClient.api.listarProductos(q)

    suspend fun historias(q: String? = null): List<HistoriaDto> = RetrofitClient.api.listarHistorias(q)

    suspend fun enviarContacto(
        nombre: String,
        email: String,
        asunto: String,
        mensaje: String
    ): ContactoResponse = RetrofitClient.api.enviarContacto(
        ContactoRequest(nombre, email, asunto, mensaje)
    )

    suspend fun enviarSolicitud(
        nombre: String,
        email: String,
        telefono: String,
        organizacion: String,
        tipo: String,
        mensaje: String
    ): SolicitudResponse = RetrofitClient.api.enviarSolicitud(
        SolicitudRequest(nombre, email, telefono, organizacion, tipo, mensaje)
    )

    suspend fun listarContactos(): List<ContactoResponse> = RetrofitClient.api.listarContactos()

    suspend fun listarSolicitudes(): List<SolicitudResponse> = RetrofitClient.api.listarSolicitudes()

    suspend fun cambiarEstadoSolicitud(id: Long, estado: String): SolicitudResponse =
        RetrofitClient.api.cambiarEstado(id, EstadoRequest(estado))
}
