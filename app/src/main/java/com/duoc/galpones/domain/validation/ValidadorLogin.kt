package com.duoc.galpones.domain.validation

/** Reglas del formulario de login. Sin Android: se puede probar con tests unitarios. */
object ValidadorLogin {

    const val LARGO_MINIMO_CLAVE = 8

    /** Exige la forma nombre@dominio.ext. */
    private val formatoCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "Ingresa tu correo"
        !formatoCorreo.matches(correo.trim()) -> "Ingresa un correo válido, por ejemplo nombre@galpones.cl"
        else -> null
    }

    fun validarClave(clave: String): String? = when {
        clave.isBlank() -> "Ingresa tu clave"
        clave.length < LARGO_MINIMO_CLAVE -> "La clave debe tener al menos $LARGO_MINIMO_CLAVE caracteres"
        else -> null
    }
}
