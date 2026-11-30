package com.duoc.galpones.domain

import kotlinx.coroutines.CancellationException

/**
 * Ejecuta una operación que puede fallar (por ejemplo, por no haber servidor).
 * Devuelve true si funcionó y false si falló, para que la app no se cierre.
 */
suspend fun intentar(operacion: suspend () -> Unit): Boolean =
    try {
        operacion()
        true
    } catch (e: CancellationException) {
        // La cancelación de una corrutina no es un error: se deja pasar.
        throw e
    } catch (e: Exception) {
        false
    }
