package com.duoc.galpones.data.remote

import com.duoc.galpones.domain.model.Accion
import com.duoc.galpones.domain.model.Alerta
import com.duoc.galpones.domain.model.Usuario
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del microservicio ms-alertas (puerto 8082). */
interface AlertasApiService {

    @GET("api/alertas")
    suspend fun obtenerAlertas(): List<Alerta>

    @PUT("api/alertas/{id}/estado")
    suspend fun actualizarEstado(@Path("id") id: Long, @Body estado: EstadoRequest): Alerta

    @POST("api/acciones")
    suspend fun crearAccion(@Body accion: Accion): Accion

    @POST("api/usuarios/login")
    suspend fun iniciarSesion(@Body credenciales: LoginRequest): Usuario
}
