package com.duoc.galpones.domain.model

/** Temperatura y humedad fuera de los galpones, obtenidas de la API externa. */
data class ClimaExterior(
    val temperatura: Double,
    val humedad: Double
)
