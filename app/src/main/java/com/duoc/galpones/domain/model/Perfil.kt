package com.duoc.galpones.domain.model

/**
 * Permisos de cada rol, hechos con POO.
 *
 * HERENCIA: cada perfil hereda los permisos del anterior y agrega uno nuevo.
 *   Perfil (abstracta) ← Operario
 *   Perfil (abstracta) ← Supervisor ← Jefatura ← Administrador
 *
 * POLIMORFISMO: la app pregunta perfil.puedeEditarUmbrales() sin saber
 * qué clase concreta es; cada subclase responde a su manera.
 */
abstract class Perfil {
    abstract val rol: Rol
    abstract val nombre: String

    // Por defecto nadie tiene permisos extra; las subclases los activan.
    open fun puedeEditarUmbrales(): Boolean = false
    open fun puedeVerResumen(): Boolean = false
    open fun puedeAdministrarUsuarios(): Boolean = false

    /** Lo que puede hacer este perfil, para mostrarlo en "Mi perfil". */
    open fun permisos(): List<String> =
        listOf("Ver galpones, historial y alertas", "Registrar observaciones y acciones")

    companion object {
        /** Crea el perfil que corresponde al rol que mandó el servidor. */
        fun desdeRol(rol: Rol): Perfil = when (rol) {
            Rol.OPERARIO -> Operario()
            Rol.SUPERVISOR -> Supervisor()
            Rol.JEFATURA -> Jefatura()
            Rol.ADMINISTRADOR -> Administrador()
        }
    }
}

/** Trabaja en el galpón: solo los permisos básicos. */
class Operario : Perfil() {
    override val rol = Rol.OPERARIO
    override val nombre = "Operario"
}

/** Además configura los umbrales de temperatura y humedad. */
open class Supervisor : Perfil() {
    override val rol = Rol.SUPERVISOR
    override val nombre = "Supervisor"
    override fun puedeEditarUmbrales() = true
    override fun permisos() = super.permisos() + "Configurar umbrales"
}

/** Todo lo del supervisor y además ve el resumen de alertas. */
open class Jefatura : Supervisor() {
    override val rol = Rol.JEFATURA
    override val nombre = "Jefatura"
    override fun puedeVerResumen() = true
    override fun permisos() = super.permisos() + "Ver resumen de alertas"
}

/** Todo lo de jefatura y además administra usuarios y roles. */
class Administrador : Jefatura() {
    override val rol = Rol.ADMINISTRADOR
    override val nombre = "Administrador"
    override fun puedeAdministrarUsuarios() = true
    override fun permisos() = super.permisos() + "Administrar usuarios y roles"
}
