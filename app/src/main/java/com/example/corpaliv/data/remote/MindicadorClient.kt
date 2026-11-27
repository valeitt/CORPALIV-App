package com.example.corpaliv.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface MindicadorApiService {
    @GET("dolar")
    suspend fun obtenerDolar(): IndicadorDto
}

object MindicadorClient {

    private const val BASE_URL = "https://mindicador.cl/api/"

    val api: MindicadorApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MindicadorApiService::class.java)
    }
}

object IndicadorRepository {
    suspend fun dolar(): IndicadorDto = MindicadorClient.api.obtenerDolar()
}
