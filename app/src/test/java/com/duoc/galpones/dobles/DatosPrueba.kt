package com.duoc.galpones.dobles

import com.duoc.galpones.domain.model.Alerta
import com.duoc.galpones.domain.model.EstadoAlerta
import com.duoc.galpones.domain.model.EstadoGalpon
import com.duoc.galpones.domain.model.Galpon
import com.duoc.galpones.domain.model.Medicion
import com.duoc.galpones.domain.model.Observacion

/** Datos de ejemplo compartidos por las pruebas. */
fun galponDePrueba(id: Int = 1) = Galpon(
    id = id, granja = "Granja Norte", nombre = "Galpón $id",
    tempMin = 20.0, tempMax = 35.0, humMin = 50.0, humMax = 80.0
)

fun medicionDePrueba(galponId: Int = 1, temperatura: Double = 27.0, id: Long = galponId.toLong()) =
    Medicion(id = id, galponId = galponId, temperatura = temperatura, humedad = 65.0, fechaHora = 1_000L)

fun alertaDePrueba(
    id: Long = 1,
    nivel: EstadoGalpon = EstadoGalpon.CRITICO,
    estado: EstadoAlerta = EstadoAlerta.PENDIENTE
) = Alerta(
    id = id, galponId = 1, nivel = nivel, temperatura = 38.2, humedad = 85.0,
    fechaHora = 1_000L, estado = estado
)

fun observacionDePrueba(id: Long = 1) = Observacion(
    id = id, galponId = 1, descripcion = "Ventilador con ruido extraño", fechaHora = 1_000L
)
