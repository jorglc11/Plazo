package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.Actividad
import com.example.domain.Prioridad

/**
 * Entidad de Room que almacena cada actividad escolar localmente en SQLite.
 */
@Entity(tableName = "actividades")
data class ActividadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val titulo: String,
    val materia: String,
    val fechaEntregaEpochDay: Long,
    val prioridad: String,
    val entregada: Boolean,
    val fechaCreacionMillis: Long,
)

/** Convierte la entidad de persistencia al modelo de dominio. */
fun ActividadEntity.aDominio(): Actividad = Actividad(
    id = id,
    titulo = titulo,
    materia = materia,
    fechaEntregaEpochDay = fechaEntregaEpochDay,
    prioridad = Prioridad.desdeNombre(prioridad),
    entregada = entregada,
    fechaCreacionMillis = fechaCreacionMillis,
)

/** Convierte el modelo de dominio a la entidad de Room. */
fun Actividad.aEntidad(): ActividadEntity = ActividadEntity(
    id = id,
    titulo = titulo.trim(),
    materia = materia.trim(),
    fechaEntregaEpochDay = fechaEntregaEpochDay,
    prioridad = prioridad.name,
    entregada = entregada,
    fechaCreacionMillis = fechaCreacionMillis,
)
