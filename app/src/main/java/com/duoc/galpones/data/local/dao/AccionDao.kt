package com.duoc.galpones.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.duoc.galpones.data.local.entity.AccionEntity

/** Copia local de las acciones registradas. La usa AccionRepositoryImpl. */
@Dao
interface AccionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(accion: AccionEntity): Long
}
