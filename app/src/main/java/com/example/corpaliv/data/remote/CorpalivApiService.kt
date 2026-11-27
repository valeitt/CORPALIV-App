package com.example.corpaliv.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CorpalivApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("api/programas")
    suspend fun listarProgramas(@Query("q") q: String? = null): List<ProgramaDto>

    @GET("api/productos")
    suspend fun listarProductos(@Query("q") q: String? = null): List<ProductoDto>

    @GET("api/historias")
    suspend fun listarHistorias(@Query("q") q: String? = null): List<HistoriaDto>

    @POST("api/contacto")
    suspend fun enviarContacto(@Body contacto: ContactoRequest): ContactoResponse

    @POST("api/solicitudes")
    suspend fun enviarSolicitud(@Body solicitud: SolicitudRequest): SolicitudResponse

    @GET("api/contacto")
    suspend fun listarContactos(): List<ContactoResponse>

    @GET("api/solicitudes")
    suspend fun listarSolicitudes(): List<SolicitudResponse>

    @PATCH("api/solicitudes/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Long,
        @Body body: EstadoRequest
    ): SolicitudResponse
}
