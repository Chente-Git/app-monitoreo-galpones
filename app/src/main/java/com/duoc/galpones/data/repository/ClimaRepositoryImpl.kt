package com.duoc.galpones.data.repository

import com.duoc.galpones.data.remote.ClimaApiService
import com.duoc.galpones.domain.model.ClimaExterior
import com.duoc.galpones.domain.repository.ClimaRepository

/** Pide a Open-Meteo el clima actual. No se guarda en Room para no mezclarlo con datos propios. */
class ClimaRepositoryImpl(
    private val api: ClimaApiService
) : ClimaRepository {

    override suspend fun obtenerClimaActual(): ClimaExterior {
        val respuesta = api.obtenerClima(LATITUD, LONGITUD, VARIABLES)
        return ClimaExterior(
            temperatura = respuesta.current.temperatura,
            humedad = respuesta.current.humedad
        )
    }

    companion object {
        // Coordenadas de Santiago. Se pueden cambiar por las de la granja.
        const val LATITUD = -33.45
        const val LONGITUD = -70.66
        const val VARIABLES = "temperature_2m,relative_humidity_2m"
    }
}
