package com.duoc.galpones.domain.repository

import com.duoc.galpones.domain.model.Alerta
import com.duoc.galpones.domain.model.EstadoAlerta
import kotlinx.coroutines.flow.Flow

/** Contrato para leer y actualizar alertas. Lo implementa AlertaRepositoryImpl. */
interface AlertaRepository {
    /** Alertas que no están resueltas. */
    fun observarActivas(): Flow<List<Alerta>>
    /** Cantidad de alertas en un estado. La usa el resumen para jefatura. */
    fun contarPorEstado(estado: EstadoAlerta): Flow<Int>
    suspend fun obtenerPorId(id: Long): Alerta?
    suspend fun actualizarEstado(id: Long, estado: EstadoAlerta)

    /** Descarga las alertas del servidor y las guarda en Room. */
    suspend fun sincronizar()
}
