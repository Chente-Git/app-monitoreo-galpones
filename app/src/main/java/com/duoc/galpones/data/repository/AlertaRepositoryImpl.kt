package com.duoc.galpones.data.repository

import com.duoc.galpones.data.local.dao.AlertaDao
import com.duoc.galpones.data.mapper.toDomain
import com.duoc.galpones.data.mapper.toEntity
import com.duoc.galpones.data.remote.AlertasApiService
import com.duoc.galpones.data.remote.EstadoRequest
import com.duoc.galpones.domain.model.Alerta
import com.duoc.galpones.domain.model.EstadoAlerta
import com.duoc.galpones.domain.repository.AlertaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** La UI lee las alertas de Room; el servidor actualiza Room. */
class AlertaRepositoryImpl(
    private val dao: AlertaDao,
    private val api: AlertasApiService
) : AlertaRepository {

    override fun observarActivas(): Flow<List<Alerta>> =
        dao.observarActivas(EstadoAlerta.RESUELTA.name).map { lista -> lista.map { it.toDomain() } }

    override fun contarPorEstado(estado: EstadoAlerta): Flow<Int> =
        dao.contarPorEstado(estado.name)

    override suspend fun obtenerPorId(id: Long): Alerta? =
        dao.obtenerPorId(id)?.toDomain()

    override suspend fun actualizarEstado(id: Long, estado: EstadoAlerta) {
        api.actualizarEstado(id, EstadoRequest(estado))
        dao.actualizarEstado(id, estado.name)
    }

    override suspend fun sincronizar() {
        val alertas = api.obtenerAlertas()
        dao.reemplazarTodas(alertas.map { it.toEntity() })
    }
}
