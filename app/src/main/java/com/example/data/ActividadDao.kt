package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Objeto de acceso a datos (DAO) de Room para gestionar actividades escolares.
 * Todas las escrituras son funciones suspendidas para no bloquear el hilo principal.
 */
@Dao
interface ActividadDao {

    /** Observa reactivamente todas las actividades almacenadas. */
    @Query("SELECT * FROM actividades")
    fun observarTodas(): Flow<List<ActividadEntity>>

    /** Obtiene las actividades pendientes una sola vez (útil al reiniciar el dispositivo). */
    @Query("SELECT * FROM actividades WHERE entregada = 0")
    suspend fun obtenerPendientes(): List<ActividadEntity>

    /** Inserta una nueva actividad y devuelve su ID autogenerado. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(actividad: ActividadEntity): Long

    /** Actualiza el estado de entrega (entregada / pendiente) de una actividad. */
    @Query("UPDATE actividades SET entregada = :entregada WHERE id = :id")
    suspend fun actualizarEstadoEntrega(id: Long, entregada: Boolean)

    /** Elimina definitivamente una actividad por su identificador. */
    @Query("DELETE FROM actividades WHERE id = :id")
    suspend fun eliminarPorId(id: Long)
}
