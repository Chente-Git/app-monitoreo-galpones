package com.duoc.galpones.domain

/** Aviso en la barra de notificaciones. Lo implementa NotificadorCritico. */
interface Notificador {
    /** Devuelve true si la notificación se envió. */
    fun notificarCritico(galponId: Int, nombre: String, temperatura: String, humedad: String): Boolean
}

/** Vibración del teléfono. La implementa Vibrador. */
interface Vibracion {
    fun vibrarAlerta()
}
