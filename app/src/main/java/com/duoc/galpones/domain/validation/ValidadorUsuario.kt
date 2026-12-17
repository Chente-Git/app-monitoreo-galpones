package com.duoc.galpones.domain.validation

/**
 * Reglas de los formularios de registro, recuperar clave y perfil.
 * Cada función devuelve el mensaje de error o null si el campo está bien.
 */
object ValidadorUsuario {

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "Ingresa tu nombre"
        nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
        nombre.trim().length > 50 -> "El nombre puede tener hasta 50 caracteres"
        else -> null
    }

    /** El correo se valida igual que en el login. */
    fun validarCorreo(correo: String): String? = ValidadorLogin.validarCorreo(correo)

    /** Clave nueva: al menos 8 caracteres y al menos un número. */
    fun validarClaveNueva(clave: String): String? = when {
        clave.isBlank() -> "Ingresa una clave"
        clave.length < ValidadorLogin.LARGO_MINIMO_CLAVE ->
            "La clave debe tener al menos ${ValidadorLogin.LARGO_MINIMO_CLAVE} caracteres"
        clave.none { it.isDigit() } -> "La clave debe tener al menos un número"
        else -> null
    }

    fun validarConfirmacion(clave: String, confirmacion: String): String? =
        if (clave != confirmacion) "Las claves no coinciden" else null

    /** En "Mi perfil" la clave es opcional: vacía significa "no la cambio". */
    fun validarClaveOpcional(clave: String): String? =
        if (clave.isEmpty()) null else validarClaveNueva(clave)
}
