package com.example.domain

/**
 * Modelo de dominio que representa una entrega escolar dentro de la aplicación Plazo.
 *
 * @property id Identificador único generado por Room.
 * @property titulo Nombre breve de la tarea, proyecto o examen.
 * @property materia Asignatura escolar correspondiente.
 * @property fechaEntregaEpochDay Fecha de entrega expresada como días desde 1970-01-01 (sin cambios por horario de verano).
 * @property prioridad Prioridad asignada (ALTA, MEDIA o BAJA).
 * @property entregada Indica si la actividad ya fue marcada como entregada.
 * @property fechaCreacionMillis Marca de tiempo en milisegundos de cuándo se registró.
 */
data class Actividad(
    val id: Long = 0L,
    val titulo: String,
    val materia: String,
    val fechaEntregaEpochDay: Long,
    val prioridad: Prioridad = Prioridad.MEDIA,
    val entregada: Boolean = false,
    val fechaCreacionMillis: Long = System.currentTimeMillis(),
)
