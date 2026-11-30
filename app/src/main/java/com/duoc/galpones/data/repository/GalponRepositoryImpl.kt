package com.duoc.galpones.data.repository

import com.duoc.galpones.data.local.dao.GalponDao
import com.duoc.galpones.data.local.dao.MedicionDao
import com.duoc.galpones.data.mapper.toDomain
import com.duoc.galpones.data.mapper.toEntity
import com.duoc.galpones.data.remote.GalponesApiService
import com.duoc.galpones.data.remote.UmbralesRequest
import com.duoc.galpones.domain.model.Galpon
import com.duoc.galpones.domain.model.Medicion
import com.duoc.galpones.domain.repository.GalponRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** La UI siempre lee de Room; el servidor actualiza Room. Así la app funciona sin conexión. */
class GalponRepositoryImpl(
    private val galponDao: GalponDao,
    private val medicionDao: MedicionDao,
    private val api: GalponesApiService
) : GalponRepository {

    override fun observarGalpones(): Flow<List<Galpon>> =
        galponDao.observarTodos().map { lista -> lista.map { it.toDomain() } }

    override fun observarGalpon(id: Int): Flow<Galpon?> =
        galponDao.observarPorId(id).map { it?.toDomain() }

    override fun observarUltimasMediciones(): Flow<List<Medicion>> =
        medicionDao.observarUltimas().map { lista -> lista.map { it.toDomain() } }

    override fun observarUltimaMedicion(galponId: Int): Flow<Medicion?> =
        medicionDao.observarUltima(galponId).map { it?.toDomain() }

    override fun observarMediciones(galponId: Int?): Flow<List<Medicion>> {
        // Sin galpón elegido se devuelve el historial de todos.
        val origen = if (galponId == null) {
            medicionDao.observarTodas()
        } else {
            medicionDao.observarPorGalpon(galponId)
        }
        return origen.map { lista -> lista.map { it.toDomain() } }
    }

    /** Primero el servidor: si falla, lanza error y Room no cambia. */
    override suspend fun actualizarUmbrales(
        id: Int,
        tempMin: Double,
        tempMax: Double,
        humMin: Double,
        humMax: Double
    ) {
        api.actualizarUmbrales(id, UmbralesRequest(tempMin, tempMax, humMin, humMax))
        galponDao.actualizarUmbrales(id, tempMin, tempMax, humMin, humMax)
    }

    override suspend fun sincronizar() {
        val galpones = api.obtenerGalpones()
        val mediciones = api.obtenerMediciones()
        galponDao.reemplazarTodos(galpones.map { it.toEntity() })
        medicionDao.reemplazarTodas(mediciones.map { it.toEntity() })
    }
}
