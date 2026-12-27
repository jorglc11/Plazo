package com.example.data

import com.example.domain.Actividad
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repositorio que desacopla el origen de datos (Room) de la lógica de presentación (ViewModel).
 */
class ActividadRepository(
    private val dao: ActividadDao,
) {
    /** Flujo reactivo con todas las actividades mapeadas al modelo de dominio. */
    val todasLasActividades: Flow<List<Actividad>> = dao.observarTodas().map { lista ->
        lista.map { it.aDominio() }
    }

    /** Consulta puntual de actividades pendientes para reprogramar alarmas tras reinicio. */
    suspend fun obtenerPendientes(): List<Actividad> {
        return dao.obtenerPendientes().map { it.aDominio() }
    }

    /** Guarda una nueva actividad y retorna el ID asignado por SQLite. */
    suspend fun guardar(actividad: Actividad): Long {
        return dao.insertar(actividad.aEntidad())
    }

    /** Cambia el estado entre pendiente y entregada. */
    suspend fun cambiarEstadoEntrega(id: Long, entregada: Boolean) {
        dao.actualizarEstadoEntrega(id, entregada)
    }

    /** Elimina permanentemente la actividad indicada. */
    suspend fun eliminar(id: Long) {
        dao.eliminarPorId(id)
    }
}
