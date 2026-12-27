package com.example.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToInt

/**
 * Clasificación visual del borde de una tarjeta según su estado y urgencia.
 */
enum class EstadoBorde {
    /** Actividad vencida (faltan menos de 0 días). Borde rojo. */
    VENCIDA,
    /** Actividad próxima a vencer (de 0 a 3 días restantes). Borde naranja. */
    PROXIMA,
    /** Actividad con más de 3 días de margen. Borde verde. */
    A_TIEMPO,
    /** Actividad ya entregada. Borde gris. */
    ENTREGADA,
}

/**
 * Errores de validación del formulario de nueva actividad.
 * Cada campo es nulo cuando su valor es válido.
 */
data class ErroresFormulario(
    val titulo: String? = null,
    val materia: String? = null,
    val fecha: String? = null,
) {
    /** Devuelve true si existe al menos un campo obligatorio faltante o inválido. */
    val hayErrores: Boolean
        get() = titulo != null || materia != null || fecha != null
}

/**
 * Claves de error independientes de recursos Android para mantener la lógica pura y testeable.
 */
object ClavesErrorFormulario {
    const val TITULO_OBLIGATORIO = "titulo_obligatorio"
    const val MATERIA_OBLIGATORIA = "materia_obligatoria"
    const val FECHA_OBLIGATORIA = "fecha_obligatoria"
}

/**
 * Reglas de negocio puras de la aplicación Plazo.
 * Separadas de Android/Compose para facilitar pruebas unitarias rápidas y deterministas.
 */
object ReglasActividades {

    /**
     * Valida que título, materia y fecha de entrega estén presentes y no vacíos.
     */
    fun validarFormulario(
        titulo: String,
        materia: String,
        fechaEntregaEpochDay: Long?,
    ): ErroresFormulario {
        val errorTitulo = if (titulo.trim().isEmpty()) {
            ClavesErrorFormulario.TITULO_OBLIGATORIO
        } else {
            null
        }
        val errorMateria = if (materia.trim().isEmpty()) {
            ClavesErrorFormulario.MATERIA_OBLIGATORIA
        } else {
            null
        }
        val errorFecha = if (fechaEntregaEpochDay == null) {
            ClavesErrorFormulario.FECHA_OBLIGATORIA
        } else {
            null
        }
        return ErroresFormulario(
            titulo = errorTitulo,
            materia = errorMateria,
            fecha = errorFecha,
        )
    }

    /**
     * Determina el color semántico del borde de la tarjeta según el estado de entrega
     * y los días restantes:
     * - Gris si está entregada.
     * - Rojo si está vencida (< 0 días).
     * - Naranja si faltan de 0 a 3 días inclusive.
     * - Verde si faltan más de 3 días.
     */
    fun determinarEstadoBorde(entregada: Boolean, diasRestantes: Int): EstadoBorde {
        return when {
            entregada -> EstadoBorde.ENTREGADA
            diasRestantes < 0 -> EstadoBorde.VENCIDA
            diasRestantes <= 3 -> EstadoBorde.PROXIMA
            else -> EstadoBorde.A_TIEMPO
        }
    }

    /**
     * Ordena una lista de actividades primero por fecha de entrega ascendente
     * y después por prioridad (Alta -> Media -> Baja). En caso de empate exacto,
     * desempata alfabéticamente por título y finalmente por id.
     */
    fun ordenarActividades(actividades: List<Actividad>): List<Actividad> {
        return actividades.sortedWith(
            compareBy<Actividad>(
                { it.fechaEntregaEpochDay },
                { it.prioridad.orden },
                { it.titulo.lowercase() },
                { it.id },
            )
        )
    }

    /**
     * Calcula el porcentaje entero (0..100) de actividades entregadas.
     * Si no existen actividades registradas, devuelve 0.
     */
    fun calcularPorcentajeAvance(actividades: List<Actividad>): Int {
        if (actividades.isEmpty()) return 0
        val entregadas = actividades.count { it.entregada }
        return ((entregadas * 100.0) / actividades.size).roundToInt().coerceIn(0, 100)
    }

    /**
     * Calcula la marca de tiempo local correspondiente a las 9:00 AM del día anterior
     * a la fecha de entrega indicada.
     */
    fun calcularMillisRecordatorio(
        fechaEntregaEpochDay: Long,
        zonaHoraria: TimeZone = TimeZone.getDefault(),
    ): Long {
        val (anio, mes, dia) = FechaUtils.fechaDesdeEpochDay(fechaEntregaEpochDay - 1L)
        val calendario = Calendar.getInstance(zonaHoraria).apply {
            clear()
            set(Calendar.YEAR, anio)
            set(Calendar.MONTH, mes - 1)
            set(Calendar.DAY_OF_MONTH, dia)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendario.timeInMillis
    }
}
