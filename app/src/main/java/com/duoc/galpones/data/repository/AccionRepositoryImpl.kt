package com.duoc.galpones.data.repository

import com.duoc.galpones.data.local.dao.AccionDao
import com.duoc.galpones.data.mapper.toEntity
import com.duoc.galpones.data.remote.AlertasApiService
import com.duoc.galpones.domain.model.Accion
import com.duoc.galpones.domain.repository.AccionRepository

/** Envía la acción al servidor y guarda en Room la respuesta (que ya trae su id). */
class AccionRepositoryImpl(
    private val dao: AccionDao,
    private val api: AlertasApiService
) : AccionRepository {

    override suspend fun registrar(accion: Accion) {
        val creada = api.crearAccion(accion)
        dao.insertar(creada.toEntity())
    }
}
