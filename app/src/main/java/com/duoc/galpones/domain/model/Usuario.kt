package com.duoc.galpones.domain.model

/** Usuario que inició sesión. La clave se queda en el servidor y nunca vuelve a la app. */
data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: Rol
)
