package com.duoc.galpones.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/** API externa Open-Meteo (https://open-meteo.com). Es gratuita y no pide clave. */
interface ClimaApiService {

    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String
    ): ClimaResponse
}
