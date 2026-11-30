package com.duoc.galpones.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.duoc.galpones.data.local.entity.GalponEntity
import kotlinx.coroutines.flow.Flow

/** Consultas de la tabla galpones. Las usa GalponRepositoryImpl. */
@Dao
interface GalponDao {

    @Query("SELECT * FROM galpones ORDER BY id")
    fun observarTodos(): Flow<List<GalponEntity>>

    @Query("SELECT * FROM galpones WHERE id = :id")
    fun observarPorId(id: Int): Flow<GalponEntity?>

    @Query("DELETE FROM galpones")
    suspend fun eliminarTodos()

    /** Borra e inserta en una sola transacción: la pantalla nunca ve la tabla vacía. */
    @Transaction
    suspend fun reemplazarTodos(galpones: List<GalponEntity>) {
        eliminarTodos()
        insertarTodos(galpones)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(galpones: List<GalponEntity>)

    /** Cambia solo los cuatro umbrales del galpón; el resto de sus datos no se toca. */
    @Query(
        "UPDATE galpones SET tempMin = :tempMin, tempMax = :tempMax, " +
                "humMin = :humMin, humMax = :humMax WHERE id = :id"
    )
    suspend fun actualizarUmbrales(
        id: Int,
        tempMin: Double,
        tempMax: Double,
        humMin: Double,
        humMax: Double
    )
}
