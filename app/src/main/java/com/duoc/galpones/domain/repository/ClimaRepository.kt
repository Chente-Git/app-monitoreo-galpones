package com.duoc.galpones.domain.repository

import com.duoc.galpones.domain.model.ClimaExterior

/** Contrato para consultar el clima. Lo implementa ClimaRepositoryImpl. */
interface ClimaRepository {
    suspend fun obtenerClimaActual(): ClimaExterior
}
