package com.duoc.galpones.data.repository

import com.duoc.galpones.data.remote.LoginRequest
import com.duoc.galpones.data.remote.PerfilRequest
import com.duoc.galpones.data.remote.RecuperarRequest
import com.duoc.galpones.data.remote.RegistroRequest
import com.duoc.galpones.data.remote.RolRequest
import com.duoc.galpones.data.remote.UsuariosApiService
import com.duoc.galpones.domain.CorreoEnUsoException
import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Usuario
import com.duoc.galpones.domain.repository.UsuarioRepository
import retrofit2.HttpException

/**
 * Usuarios contra ms-alertas. Los usuarios NO se guardan en Room:
 * son datos personales y siempre se leen frescos del servidor.
 */
class UsuarioRepositoryImpl(
    private val api: UsuariosApiService
) : UsuarioRepository {

    override suspend fun iniciarSesion(correo: String, clave: String): Usuario? =
        try {
            api.iniciarSesion(LoginRequest(correo, clave))
        } catch (e: HttpException) {
            // 401 significa credenciales incorrectas; otro código es un error del servidor.
            if (e.code() == 401) null else throw e
        }

    override suspend fun registrar(nombre: String, correo: String, clave: String): Usuario =
        try {
            api.registrar(RegistroRequest(nombre, correo, clave))
        } catch (e: HttpException) {
            // 409 (conflicto) significa que el correo ya está registrado.
            if (e.code() == 409) throw CorreoEnUsoException() else throw e
        }

    override suspend fun recuperarClave(correo: String): String? =
        try {
            api.recuperarClave(RecuperarRequest(correo)).claveTemporal
        } catch (e: HttpException) {
            // 404 significa que no existe una cuenta con ese correo.
            if (e.code() == 404) null else throw e
        }

    override suspend fun actualizarPerfil(
        id: Int, nombre: String, correo: String, claveNueva: String?
    ): Usuario =
        try {
            api.actualizarPerfil(id, PerfilRequest(nombre, correo, claveNueva))
        } catch (e: HttpException) {
            if (e.code() == 409) throw CorreoEnUsoException() else throw e
        }

    override suspend fun listar(): List<Usuario> = api.listar()

    override suspend fun cambiarRol(id: Int, rol: Rol): Usuario = api.cambiarRol(id, RolRequest(rol))

    override suspend fun eliminar(id: Int) = api.eliminar(id)
}
