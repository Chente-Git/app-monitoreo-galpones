package com.duoc.galpones.domain.repository

import com.duoc.galpones.domain.model.Rol
import com.duoc.galpones.domain.model.Usuario

/** Contrato del inicio de sesión. Lo implementa UsuarioRepositoryImpl. */
interface UsuarioRepository {
    /** Devuelve null si las credenciales son incorrectas. Lanza error si no hay servidor. */
    suspend fun iniciarSesion(correo: String, clave: String, rol: Rol): Usuario?
}
