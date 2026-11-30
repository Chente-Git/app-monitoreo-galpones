package com.duoc.galpones.domain.repository

import com.duoc.galpones.domain.model.Accion

/** Contrato para registrar acciones. Lo implementa AccionRepositoryImpl. */
interface AccionRepository {
    suspend fun registrar(accion: Accion)
}
