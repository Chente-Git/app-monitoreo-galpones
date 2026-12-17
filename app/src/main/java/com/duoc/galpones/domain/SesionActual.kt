package com.duoc.galpones.domain

import com.duoc.galpones.domain.model.Perfil
import com.duoc.galpones.domain.model.Usuario

/** Guarda en memoria al usuario que inició sesión. */
object SesionActual {

    var usuario: Usuario? = null
        private set

    /** Permisos del usuario actual (null si nadie inició sesión). */
    val perfil: Perfil?
        get() = usuario?.let { Perfil.desdeRol(it.rol) }

    /** También se usa para refrescar los datos después de editar el perfil. */
    fun iniciar(usuario: Usuario) {
        this.usuario = usuario
    }

    fun cerrar() {
        usuario = null
    }
}
