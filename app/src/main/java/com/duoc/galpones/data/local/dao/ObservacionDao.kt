package com.duoc.galpones.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.duoc.galpones.data.local.entity.ObservacionEntity
import kotlinx.coroutines.flow.Flow

/** Consultas de la tabla observaciones. Las usa ObservacionRepositoryImpl. */
@Dao
interface ObservacionDao {

    @Query("SELECT * FROM observaciones WHERE galponId = :galponId ORDER BY fechaHora DESC")
    fun observarPorGalpon(galponId: Int): Flow<List<ObservacionEntity>>

    @Query("SELECT * FROM observaciones WHERE id = :id")
    suspend fun obtenerPorId(id: Long): ObservacionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(observacion: ObservacionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(observaciones: List<ObservacionEntity>)

    @Query("DELETE FROM observaciones WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM observaciones")
    suspend fun eliminarTodas()

    @Transaction
    suspend fun reemplazarTodas(observaciones: List<ObservacionEntity>) {
        eliminarTodas()
        insertarTodas(observaciones)
    }
}
