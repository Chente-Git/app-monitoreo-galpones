package com.duoc.galpones.domain.repository

import com.duoc.galpones.domain.model.Observacion
import kotlinx.coroutines.flow.Flow

/** Contrato del CRUD de observaciones. Lo implementa ObservacionRepositoryImpl. */
interface ObservacionRepository {
    fun observarPorGalpon(galponId: Int): Flow<List<Observacion>>
    suspend fun obtenerPorId(id: Long): Observacion?
    suspend fun registrar(observacion: Observacion)
    suspend fun actualizar(observacion: Observacion)
    suspend fun eliminar(id: Long)

    /** Descarga las observaciones del servidor y las guarda en Room. */
    suspend fun sincronizar()
}
