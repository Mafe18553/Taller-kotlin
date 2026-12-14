package com.mafe.tarjetapresentacion

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TareaDao {

    @Insert
    suspend fun insertar(tarea: Tarea)

    @Query("SELECT * FROM Tarea")
    suspend fun todas(): List<Tarea>

    @Delete
    suspend fun eliminar(tarea: Tarea)
}
