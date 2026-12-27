package com.example.domain

import java.util.Calendar
import java.util.Locale

/**
 * Utilidades de fechas civiles compatibles con API 24+ (sin depender de java.time).
 * Trabaja con días desde el epoch gregoriano (1970-01-01 = 0) para evitar errores por
 * zona horaria o cambios de horario de verano al calcular días restantes.
 */
object FechaUtils {

    private const val MILIS_POR_DIA = 86_400_000L

    private val MESES_CORTOS_ES = arrayOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic"
    )

    /**
     * Convierte una fecha gregoriana civil (año, mes 1..12, día 1..31) a días desde 1970-01-01.
     * Implementa el algoritmo exacto de Howard Hinnant.
     */
    fun epochDayDesdeFecha(anio: Int, mes: Int, dia: Int): Long {
        val y = if (mes <= 2) anio.toLong() - 1L else anio.toLong()
        val era = (if (y >= 0L) y else y - 399L) / 400L
        val yoe = y - era * 400L
        val m = mes.toLong()
        val doy = (153L * (m + (if (m > 2L) -3L else 9L)) + 2L) / 5L + dia.toLong() - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146_097L + doe - 719_468L
    }

    /**
     * Convierte días desde 1970-01-01 a una terna (año, mes 1..12, día 1..31).
     */
    fun fechaDesdeEpochDay(epochDay: Long): Triple<Int, Int, Int> {
        val z = epochDay + 719_468L
        val era = (if (z >= 0L) z else z - 146_096L) / 146_097L
        val doe = z - era * 146_097L
        val yoe = (doe - doe / 1460L + doe / 36_524L - doe / 146_096L) / 365L
        val y = yoe + era * 400L
        val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
        val mp = (5L * doy + 2L) / 153L
        val d = doy - (153L * mp + 2L) / 5L + 1L
        val m = mp + (if (mp < 10L) 3L else -9L)
        val anioFinal = y + (if (m <= 2L) 1L else 0L)
        return Triple(anioFinal.toInt(), m.toInt(), d.toInt())
    }

    /** Obtiene la fecha actual del dispositivo como epochDay local. */
    fun hoyEpochDay(calendario: Calendar = Calendar.getInstance()): Long {
        val anio = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH) + 1
        val dia = calendario.get(Calendar.DAY_OF_MONTH)
        return epochDayDesdeFecha(anio, mes, dia)
    }

    /** Convierte milisegundos UTC (como los devuelve Material 3 DatePicker) a epochDay. */
    fun epochDayDesdeMillisUtc(utcMillis: Long): Long {
        return Math.floorDiv(utcMillis, MILIS_POR_DIA)
    }

    /** Convierte un epochDay a milisegundos UTC a medianoche (para inicializar DatePicker). */
    fun millisUtcDesdeEpochDay(epochDay: Long): Long {
        return epochDay * MILIS_POR_DIA
    }

    /**
     * Formatea un epochDay en formato legible en español, por ejemplo: "15 ene 2027".
     */
    fun formatearFechaCortaEs(epochDay: Long): String {
        val (anio, mes, dia) = fechaDesdeEpochDay(epochDay)
        val mesNombre = MESES_CORTOS_ES[(mes - 1).coerceIn(0, 11)]
        return String.format(Locale("es", "MX"), "%d %s %d", dia, mesNombre, anio)
    }

    /**
     * Formatea un epochDay en formato ISO "YYYY-MM-DD", por ejemplo: "2026-12-22".
     */
    fun formatearFechaIso(epochDay: Long): String {
        val (anio, mes, dia) = fechaDesdeEpochDay(epochDay)
        return String.format(Locale.US, "%04d-%02d-%02d", anio, mes, dia)
    }

    /**
     * Calcula los días restantes hasta [fechaEntregaEpochDay] tomando [hoyEpochDay] como referencia.
     * - Valor negativo: la actividad ya está vencida.
     * - 0: vence hoy.
     * - Valor positivo: días que faltan para la entrega.
     */
    fun calcularDiasRestantes(
        fechaEntregaEpochDay: Long,
        hoyEpochDay: Long = hoyEpochDay(),
    ): Int {
        return (fechaEntregaEpochDay - hoyEpochDay).toInt()
    }
}
