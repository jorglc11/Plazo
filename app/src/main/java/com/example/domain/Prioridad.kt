package com.example.domain

/**
 * Nivel de prioridad de una actividad escolar.
 * El valor [orden] permite ordenar de mayor a menor urgencia (Alta -> Media -> Baja).
 */
enum class Prioridad(val orden: Int) {
    ALTA(0),
    MEDIA(1),
    BAJA(2);

    companion object {
        /** Convierte un texto almacenado en base de datos a [Prioridad], usando [MEDIA] por defecto. */
        fun desdeNombre(valor: String): Prioridad =
            entries.firstOrNull { it.name.equals(valor, ignoreCase = true) } ?: MEDIA
    }
}
