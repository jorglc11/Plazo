package com.example

import com.example.domain.Actividad
import com.example.domain.ClavesErrorFormulario
import com.example.domain.EstadoBorde
import com.example.domain.FechaUtils
import com.example.domain.Prioridad
import com.example.domain.ReglasActividades
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/**
 * Pruebas unitarias de las reglas de negocio principales de Plazo:
 * días restantes, colores de borde, validación del formulario, ordenamiento,
 * porcentaje de avance y cálculo de la hora del recordatorio.
 */
class ReglasActividadesTest {

    // -------------------------------------------------------------------------
    // Días restantes y utilidades de fecha
    // -------------------------------------------------------------------------

    @Test
    fun calcularDiasRestantes_entregaHoy_devuelveCero() {
        val hoy = FechaUtils.epochDayDesdeFecha(2026, 12, 26)
        assertEquals(0, FechaUtils.calcularDiasRestantes(hoy, hoy))
    }

    @Test
    fun calcularDiasRestantes_entregaVencida_devuelveNegativo() {
        val hoy = FechaUtils.epochDayDesdeFecha(2026, 12, 26)
        val vencida = FechaUtils.epochDayDesdeFecha(2026, 12, 23)
        assertEquals(-3, FechaUtils.calcularDiasRestantes(vencida, hoy))
    }

    @Test
    fun calcularDiasRestantes_cruceDeAnioYBisiesto_esExacto() {
        val finDeAnio = FechaUtils.epochDayDesdeFecha(2027, 12, 30)
        val inicioSiguiente = FechaUtils.epochDayDesdeFecha(2028, 1, 2)
        assertEquals(3, FechaUtils.calcularDiasRestantes(inicioSiguiente, finDeAnio))

        // 2028 es año bisiesto (febrero tiene 29 días)
        val feb28 = FechaUtils.epochDayDesdeFecha(2028, 2, 28)
        val mar1 = FechaUtils.epochDayDesdeFecha(2028, 3, 1)
        assertEquals(2, FechaUtils.calcularDiasRestantes(mar1, feb28))
    }

    @Test
    fun conversionEpochDay_idaYVuelta_conservaFechaOriginal() {
        val epoch = FechaUtils.epochDayDesdeFecha(2027, 5, 19)
        assertEquals(Triple(2027, 5, 19), FechaUtils.fechaDesdeEpochDay(epoch))
        assertEquals("2027-05-19", FechaUtils.formatearFechaIso(epoch))
        val millisUtc = FechaUtils.millisUtcDesdeEpochDay(epoch)
        assertEquals(epoch, FechaUtils.epochDayDesdeMillisUtc(millisUtc))
    }

    // -------------------------------------------------------------------------
    // Color/estado del borde según fecha y entrega
    // -------------------------------------------------------------------------

    @Test
    fun determinarEstadoBorde_respetaTodasLasReglas() {
        assertEquals(EstadoBorde.VENCIDA, ReglasActividades.determinarEstadoBorde(false, -1))
        assertEquals(EstadoBorde.PROXIMA, ReglasActividades.determinarEstadoBorde(false, 0))
        assertEquals(EstadoBorde.PROXIMA, ReglasActividades.determinarEstadoBorde(false, 3))
        assertEquals(EstadoBorde.A_TIEMPO, ReglasActividades.determinarEstadoBorde(false, 4))
        // Aunque esté vencida, una actividad entregada siempre lleva borde gris
        assertEquals(EstadoBorde.ENTREGADA, ReglasActividades.determinarEstadoBorde(true, -5))
        assertEquals(EstadoBorde.ENTREGADA, ReglasActividades.determinarEstadoBorde(true, 10))
    }

    // -------------------------------------------------------------------------
    // Validación del formulario
    // -------------------------------------------------------------------------

    @Test
    fun validarFormulario_todosVacios_marcaLosTresErrores() {
        val resultado = ReglasActividades.validarFormulario(
            titulo = "   ",
            materia = "",
            fechaEntregaEpochDay = null,
        )
        assertTrue(resultado.hayErrores)
        assertEquals(ClavesErrorFormulario.TITULO_OBLIGATORIO, resultado.titulo)
        assertEquals(ClavesErrorFormulario.MATERIA_OBLIGATORIA, resultado.materia)
        assertEquals(ClavesErrorFormulario.FECHA_OBLIGATORIA, resultado.fecha)
    }

    @Test
    fun validarFormulario_faltaSoloFecha_reportaUnicamenteFecha() {
        val resultado = ReglasActividades.validarFormulario(
            titulo = "Ensayo final",
            materia = "Historia",
            fechaEntregaEpochDay = null,
        )
        assertTrue(resultado.hayErrores)
        assertNull(resultado.titulo)
        assertNull(resultado.materia)
        assertEquals(ClavesErrorFormulario.FECHA_OBLIGATORIA, resultado.fecha)
    }

    @Test
    fun validarFormulario_camposCompletos_esValido() {
        val resultado = ReglasActividades.validarFormulario(
            titulo = "Práctica de laboratorio",
            materia = "Física",
            fechaEntregaEpochDay = FechaUtils.epochDayDesdeFecha(2027, 1, 15),
        )
        assertFalse(resultado.hayErrores)
    }

    // -------------------------------------------------------------------------
    // Ordenamiento (fecha ascendente -> prioridad Alta, Media, Baja)
    // -------------------------------------------------------------------------

    @Test
    fun ordenarActividades_ordenaPorFechaYLuegoPorPrioridad() {
        val dia1 = FechaUtils.epochDayDesdeFecha(2027, 1, 10)
        val dia2 = FechaUtils.epochDayDesdeFecha(2027, 1, 12)

        val a1 = Actividad(id = 1, titulo = "T1", materia = "M", fechaEntregaEpochDay = dia2, prioridad = Prioridad.ALTA)
        val a2 = Actividad(id = 2, titulo = "T2", materia = "M", fechaEntregaEpochDay = dia1, prioridad = Prioridad.BAJA)
        val a3 = Actividad(id = 3, titulo = "T3", materia = "M", fechaEntregaEpochDay = dia1, prioridad = Prioridad.ALTA)
        val a4 = Actividad(id = 4, titulo = "T4", materia = "M", fechaEntregaEpochDay = dia1, prioridad = Prioridad.MEDIA)

        val ordenadas = ReglasActividades.ordenarActividades(listOf(a1, a2, a3, a4))

        assertEquals(listOf(3L, 4L, 2L, 1L), ordenadas.map { it.id })
    }

    // -------------------------------------------------------------------------
    // Porcentaje de avance
    // -------------------------------------------------------------------------

    @Test
    fun calcularPorcentajeAvance_listaVacia_devuelveCero() {
        assertEquals(0, ReglasActividades.calcularPorcentajeAvance(emptyList()))
    }

    @Test
    fun calcularPorcentajeAvance_calculaYRedondeaCorrectamente() {
        val dia = FechaUtils.epochDayDesdeFecha(2027, 2, 1)
        val ninguna = listOf(
            Actividad(id = 1, titulo = "A", materia = "M", fechaEntregaEpochDay = dia, entregada = false),
            Actividad(id = 2, titulo = "B", materia = "M", fechaEntregaEpochDay = dia, entregada = false),
        )
        assertEquals(0, ReglasActividades.calcularPorcentajeAvance(ninguna))

        val dosDeTres = listOf(
            Actividad(id = 1, titulo = "A", materia = "M", fechaEntregaEpochDay = dia, entregada = true),
            Actividad(id = 2, titulo = "B", materia = "M", fechaEntregaEpochDay = dia, entregada = true),
            Actividad(id = 3, titulo = "C", materia = "M", fechaEntregaEpochDay = dia, entregada = false),
        )
        assertEquals(67, ReglasActividades.calcularPorcentajeAvance(dosDeTres))

        val todas = dosDeTres.map { it.copy(entregada = true) }
        assertEquals(100, ReglasActividades.calcularPorcentajeAvance(todas))
    }

    // -------------------------------------------------------------------------
    // Programación del recordatorio un día antes a las 9:00
    // -------------------------------------------------------------------------

    @Test
    fun calcularMillisRecordatorio_devuelveDiaAnteriorALasNueve() {
        val zona = TimeZone.getTimeZone("America/Mexico_City")
        val fechaEntrega = FechaUtils.epochDayDesdeFecha(2027, 3, 15)
        val millis = ReglasActividades.calcularMillisRecordatorio(fechaEntrega, zona)

        val cal = Calendar.getInstance(zona).apply { timeInMillis = millis }
        assertEquals(2027, cal.get(Calendar.YEAR))
        assertEquals(Calendar.MARCH, cal.get(Calendar.MONTH))
        assertEquals(14, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
        assertEquals(0, cal.get(Calendar.SECOND))
    }
}
