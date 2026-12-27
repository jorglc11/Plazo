package com.example.notifications

import com.example.domain.Actividad

/**
 * Contrato para programar y cancelar recordatorios locales de actividades escolares.
 * Permite desacoplar el ViewModel de [android.app.AlarmManager].
 */
interface ProgramadorRecordatorios {
    /** Programa un recordatorio local un día antes del vencimiento a las 9:00. */
    fun programar(actividad: Actividad)

    /** Cancela el recordatorio asociado al identificador de la actividad. */
    fun cancelar(actividadId: Long)
}
