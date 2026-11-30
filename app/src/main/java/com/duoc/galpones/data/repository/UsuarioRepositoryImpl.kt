package com.duoc.galpones.data.repository

import com.duoc.galpones.data.remote.AlertasApiService
import com.duoc.galpones.data.remote.LoginRequest
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Usuario
import com.duoc.galpones.domain.repository.UsuarioRepository
import retrofit2.HttpException

/** Inicio de sesión contra ms-alertas. */
class UsuarioRepositoryImpl(
    private val api: AlertasApiService
) : UsuarioRepository {

    override suspend fun iniciarSesion(correo: String, clave: String, rol: Rol): Usuario? =
        try {
            api.iniciarSesion(LoginRequest(correo, clave, rol))
        } catch (e: HttpException) {
            // 401 significa credenciales incorrectas; otro código es un error del servidor.
            if (e.code() == 401) null else throw e
        }
}
