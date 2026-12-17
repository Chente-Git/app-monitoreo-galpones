package com.duoc.galpones.ui.navigation

/** Nombres de las rutas de navegación. Las que llevan argumento se arman con sus funciones. */
object Rutas {
    const val ARG_GALPON_ID = "galponId"
    const val ARG_ALERTA_ID = "alertaId"
    const val ARG_OBSERVACION_ID = "observacionId"

    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR_CLAVE = "recuperar-clave"
    const val PERFIL = "perfil"
    const val USUARIOS = "usuarios"
    const val INICIO = "inicio"
    const val DETALLE = "detalle/{$ARG_GALPON_ID}"
    const val HISTORIAL = "historial"
    const val UMBRALES = "umbrales"
    const val OBSERVACION = "observacion"
    const val EDITAR_OBSERVACION = "observacion/{$ARG_OBSERVACION_ID}"
    const val ALERTAS = "alertas"
    const val ACCION = "accion/{$ARG_ALERTA_ID}"
    const val RESUMEN = "resumen"

    /** Arma la ruta con el id ya puesto, por ejemplo detalle/2. */
    fun detalle(galponId: Int) = "detalle/$galponId"
    fun accion(alertaId: Long) = "accion/$alertaId"
    fun editarObservacion(observacionId: Long) = "observacion/$observacionId"
}
