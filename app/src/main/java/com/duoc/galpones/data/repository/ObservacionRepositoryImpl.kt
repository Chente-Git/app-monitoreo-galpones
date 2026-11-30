package com.duoc.galpones.data.repository

import com.duoc.galpones.data.local.dao.ObservacionDao
import com.duoc.galpones.data.mapper.toDomain
import com.duoc.galpones.data.mapper.toEntity
import com.duoc.galpones.data.remote.GalponesApiService
import com.duoc.galpones.domain.model.Observacion
import com.duoc.galpones.domain.repository.ObservacionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** CRUD de observaciones: cada cambio va primero al servidor y después a Room. */
class ObservacionRepositoryImpl(
    private val dao: ObservacionDao,
    private val api: GalponesApiService
) : ObservacionRepository {

    override fun observarPorGalpon(galponId: Int): Flow<List<Observacion>> =
        dao.observarPorGalpon(galponId).map { lista -> lista.map { it.toDomain() } }

    override suspend fun obtenerPorId(id: Long): Observacion? =
        dao.obtenerPorId(id)?.toDomain()

    // Crear
    override suspend fun registrar(observacion: Observacion) {
        val creada = api.crearObservacion(observacion)
        dao.insertar(creada.toEntity())
    }

    // Actualizar
    override suspend fun actualizar(observacion: Observacion) {
        val actualizada = api.actualizarObservacion(observacion.id, observacion)
        dao.insertar(actualizada.toEntity()) // mismo id: reemplaza la fila
    }

    // Eliminar
    override suspend fun eliminar(id: Long) {
        api.eliminarObservacion(id)
        dao.eliminar(id)
    }

    // Leer
    override suspend fun sincronizar() {
        val observaciones = api.obtenerObservaciones()
        dao.reemplazarTodas(observaciones.map { it.toEntity() })
    }
}
