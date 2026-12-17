package com.duoc.galpones.data.remote

import com.duoc.galpones.domain.model.Usuario
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints de usuarios del microservicio ms-alertas (puerto 8082). */
interface UsuariosApiService {

    @POST("api/usuarios/login")
    suspend fun iniciarSesion(@Body datos: LoginRequest): Usuario

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body datos: RegistroRequest): Usuario

    @POST("api/usuarios/recuperar-clave")
    suspend fun recuperarClave(@Body datos: RecuperarRequest): RecuperarResponse

    // CRUD de usuarios (listar, editar, cambiar rol y eliminar)
    @GET("api/usuarios")
    suspend fun listar(): List<Usuario>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(@Path("id") id: Int, @Body datos: PerfilRequest): Usuario

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Int, @Body datos: RolRequest): Usuario

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}
