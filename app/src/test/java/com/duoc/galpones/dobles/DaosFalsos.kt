package com.duoc.galpones.dobles

import com.duoc.galpones.data.local.dao.AccionDao
import com.duoc.galpones.data.local.dao.AlertaDao
import com.duoc.galpones.data.local.dao.GalponDao
import com.duoc.galpones.data.local.dao.MedicionDao
import com.duoc.galpones.data.local.dao.ObservacionDao
import com.duoc.galpones.data.local.entity.AccionEntity
import com.duoc.galpones.data.local.entity.AlertaEntity
import com.duoc.galpones.data.local.entity.GalponEntity
import com.duoc.galpones.data.local.entity.MedicionEntity
import com.duoc.galpones.data.local.entity.ObservacionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

// DAOs falsos: reemplazan a Room con listas en memoria para probar los repositorios.

class GalponDaoFalso : GalponDao {
    val filas = MutableStateFlow<List<GalponEntity>>(emptyList())

    override fun observarTodos() = filas
    override fun observarPorId(id: Int) = filas.map { lista -> lista.firstOrNull { it.id == id } }
    override suspend fun insertarTodos(galpones: List<GalponEntity>) {
        filas.value = filas.value + galpones
    }

    override suspend fun eliminarTodos() {
        filas.value = emptyList()
    }

    override suspend fun actualizarUmbrales(
        id: Int, tempMin: Double, tempMax: Double, humMin: Double, humMax: Double
    ) {
        filas.value = filas.value.map {
            if (it.id == id) {
                it.copy(tempMin = tempMin, tempMax = tempMax, humMin = humMin, humMax = humMax)
            } else it
        }
    }
}

class MedicionDaoFalso : MedicionDao {
    val filas = MutableStateFlow<List<MedicionEntity>>(emptyList())

    override fun observarUltimas() = filas
    override fun observarUltima(galponId: Int) =
        filas.map { lista -> lista.firstOrNull { it.galponId == galponId } }

    override fun observarTodas() = filas
    override fun observarPorGalpon(galponId: Int) =
        filas.map { lista -> lista.filter { it.galponId == galponId } }

    override suspend fun insertarTodas(mediciones: List<MedicionEntity>) {
        filas.value = filas.value + mediciones
    }

    override suspend fun eliminarTodas() {
        filas.value = emptyList()
    }
}

class AlertaDaoFalso : AlertaDao {
    val filas = MutableStateFlow<List<AlertaEntity>>(emptyList())

    override fun observarActivas(estadoResuelta: String) =
        filas.map { lista -> lista.filter { it.estado != estadoResuelta } }

    override suspend fun obtenerPorId(id: Long) = filas.value.firstOrNull { it.id == id }
    override fun contarPorEstado(estado: String) =
        filas.map { lista -> lista.count { it.estado == estado } }

    override suspend fun insertarTodas(alertas: List<AlertaEntity>) {
        filas.value = filas.value + alertas
    }

    override suspend fun eliminarTodas() {
        filas.value = emptyList()
    }

    override suspend fun actualizarEstado(id: Long, estado: String) {
        filas.value = filas.value.map { if (it.id == id) it.copy(estado = estado) else it }
    }
}

class AccionDaoFalso : AccionDao {
    val filas = mutableListOf<AccionEntity>()

    override suspend fun insertar(accion: AccionEntity): Long {
        filas.add(accion)
        return accion.id
    }
}

class ObservacionDaoFalso : ObservacionDao {
    val filas = MutableStateFlow<List<ObservacionEntity>>(emptyList())

    override fun observarPorGalpon(galponId: Int) =
        filas.map { lista -> lista.filter { it.galponId == galponId } }

    override suspend fun obtenerPorId(id: Long) = filas.value.firstOrNull { it.id == id }

    override suspend fun insertar(observacion: ObservacionEntity): Long {
        // Igual que Room con REPLACE: si el id ya existe, se reemplaza.
        filas.value = filas.value.filter { it.id != observacion.id } + observacion
        return observacion.id
    }

    override suspend fun insertarTodas(observaciones: List<ObservacionEntity>) {
        filas.value = filas.value + observaciones
    }

    override suspend fun eliminar(id: Long) {
        filas.value = filas.value.filter { it.id != id }
    }

    override suspend fun eliminarTodas() {
        filas.value = emptyList()
    }
}
