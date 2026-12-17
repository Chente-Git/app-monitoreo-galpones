package com.duoc.galpones.domain.repository

import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Usuario

/**
 * Contrato de todo lo que tiene que ver con usuarios. Lo implementa UsuarioRepositoryImpl.
 * Si no hay servidor, las funciones lanzan una excepción que atrapa el ViewModel.
 */
interface UsuarioRepository {
    /** Devuelve null si el correo o la clave son incorrectos. */
    suspend fun iniciarSesion(correo: String, clave: String): Usuario?

    /** Lanza CorreoEnUsoException si el correo ya existe. */
    suspend fun registrar(nombre: String, correo: String, clave: String): Usuario

    /** Devuelve la clave temporal, o null si no hay cuenta con ese correo. */
    suspend fun recuperarClave(correo: String): String?

    /** claveNueva null = no cambiar la clave. Lanza CorreoEnUsoException si el correo es de otro. */
    suspend fun actualizarPerfil(id: Int, nombre: String, correo: String, claveNueva: String?): Usuario

    suspend fun listar(): List<Usuario>
    suspend fun cambiarRol(id: Int, rol: Rol): Usuario
    suspend fun eliminar(id: Int)
}
