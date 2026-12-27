package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.Actividad
import com.example.domain.ReglasActividades

/**
 * Gestiona el canal de notificaciones y la programación/cancelación de recordatorios locales
 * con [AlarmManager]. Usa [AlarmManager.setAndAllowWhileIdle] para no requerir permisos
 * restringidos de alarmas exactas y cumplir con las políticas de Google Play.
 */
class RecordatorioScheduler(
    private val context: Context,
) : ProgramadorRecordatorios {

    private val alarmManager: AlarmManager? =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    override fun programar(actividad: Actividad) {
        if (actividad.id <= 0L || actividad.entregada) return
        val manager = alarmManager ?: return

        val momentoMillis = ReglasActividades.calcularMillisRecordatorio(
            fechaEntregaEpochDay = actividad.fechaEntregaEpochDay
        )
        // Si las 9:00 del día anterior ya pasaron, no disparamos una alarma atrasada.
        if (momentoMillis <= System.currentTimeMillis()) {
            cancelar(actividad.id)
            return
        }

        val pendingIntent = crearPendingIntent(
            context = context,
            actividadId = actividad.id,
            titulo = actividad.titulo,
            materia = actividad.materia,
            prioridadNombre = actividad.prioridad.name,
            banderas = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return

        // Si el sistema ya concede alarmas exactas en Android 12+, aprovechamos mayor precisión;
        // en caso contrario usamos setAndAllowWhileIdle sin solicitar permisos especiales.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
            manager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                momentoMillis,
                pendingIntent,
            )
        } else {
            manager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                momentoMillis,
                pendingIntent,
            )
        }
    }

    override fun cancelar(actividadId: Long) {
        if (actividadId <= 0L) return
        val manager = alarmManager ?: return
        val pendingIntent = crearPendingIntent(
            context = context,
            actividadId = actividadId,
            titulo = "",
            materia = "",
            prioridadNombre = "",
            banderas = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            manager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    companion object {
        const val CANAL_ID = "plazo_recordatorios_entregas"
        const val EXTRA_ACTIVIDAD_ID = "extra_actividad_id"
        const val EXTRA_TITULO = "extra_titulo"
        const val EXTRA_MATERIA = "extra_materia"
        const val EXTRA_PRIORIDAD = "extra_prioridad"

        /**
         * Crea el canal de notificaciones en Android 8.0+ (Oreo) de forma idempotente.
         */
        fun crearCanalSiEsNecesario(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                val canal = NotificationChannel(
                    CANAL_ID,
                    context.getString(R.string.notif_canal_nombre),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.notif_canal_descripcion)
                    enableVibration(true)
                }
                manager.createNotificationChannel(canal)
            }
        }

        /** Verifica si la app cuenta con permiso para publicar notificaciones. */
        fun tienePermisoNotificaciones(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        private fun crearPendingIntent(
            context: Context,
            actividadId: Long,
            titulo: String,
            materia: String,
            prioridadNombre: String,
            banderas: Int,
        ): PendingIntent? {
            val intent = Intent(context, RecordatorioReceiver::class.java).apply {
                action = "com.aistudio.plazo.escolar.RECORDATORIO_$actividadId"
                putExtra(EXTRA_ACTIVIDAD_ID, actividadId)
                putExtra(EXTRA_TITULO, titulo)
                putExtra(EXTRA_MATERIA, materia)
                putExtra(EXTRA_PRIORIDAD, prioridadNombre)
            }
            return PendingIntent.getBroadcast(
                context,
                actividadId.toInt(),
                intent,
                banderas,
            )
        }
    }
}
