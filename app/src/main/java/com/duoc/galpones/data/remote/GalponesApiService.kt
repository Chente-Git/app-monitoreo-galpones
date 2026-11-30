package com.duoc.galpones.data.remote

import com.duoc.galpones.domain.model.Galpon
import com.duoc.galpones.domain.model.Medicion
import com.duoc.galpones.domain.model.Observacion
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del microservicio ms-galpones (puerto 8081). Retrofit genera el código. */
interface GalponesApiService {

    @GET("api/galpones")
    suspend fun obtenerGalpones(): List<Galpon>

    @PUT("api/galpones/{id}/umbrales")
    suspend fun actualizarUmbrales(@Path("id") id: Int, @Body umbrales: UmbralesRequest): Galpon

    @GET("api/mediciones")
    suspend fun obtenerMediciones(): List<Medicion>

    // CRUD de observaciones
    @GET("api/observaciones")
    suspend fun obtenerObservaciones(): List<Observacion>

    @POST("api/observaciones")
    suspend fun crearObservacion(@Body observacion: Observacion): Observacion

    @PUT("api/observaciones/{id}")
    suspend fun actualizarObservacion(
        @Path("id") id: Long,
        @Body observacion: Observacion
    ): Observacion

    @DELETE("api/observaciones/{id}")
    suspend fun eliminarObservacion(@Path("id") id: Long)
}
