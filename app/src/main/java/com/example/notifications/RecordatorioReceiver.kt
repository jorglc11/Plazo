package com.example.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.Prioridad

/**
 * Receptor que muestra la notificación local cuando llega el recordatorio programado
 * (un día antes del vencimiento a las 9:00).
 */
class RecordatorioReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (!RecordatorioScheduler.tienePermisoNotificaciones(context)) return

        RecordatorioScheduler.crearCanalSiEsNecesario(context)

        val actividadId = intent.getLongExtra(RecordatorioScheduler.EXTRA_ACTIVIDAD_ID, 0L)
        val tituloActividad = intent.getStringExtra(RecordatorioScheduler.EXTRA_TITULO).orEmpty()
        val materia = intent.getStringExtra(RecordatorioScheduler.EXTRA_MATERIA).orEmpty()
        val prioridadRaw = intent.getStringExtra(RecordatorioScheduler.EXTRA_PRIORIDAD).orEmpty()
        val prioridad = Prioridad.desdeNombre(prioridadRaw)

        if (tituloActividad.isBlank()) return

        val prioridadTexto = when (prioridad) {
            Prioridad.ALTA -> context.getString(R.string.prioridad_alta).lowercase()
            Prioridad.MEDIA -> context.getString(R.string.prioridad_media).lowercase()
            Prioridad.BAJA -> context.getString(R.string.prioridad_baja).lowercase()
        }

        // Al tocar la notificación, el estudiante abre directamente Plazo.
        val abrirAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val abrirPendingIntent = PendingIntent.getActivity(
            context,
            actividadId.toInt(),
            abrirAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notificacion = NotificationCompat.Builder(context, RecordatorioScheduler.CANAL_ID)
            .setSmallIcon(R.drawable.ic_stat_plazo)
            .setContentTitle(context.getString(R.string.notif_titulo, tituloActividad))
            .setContentText(context.getString(R.string.notif_cuerpo, materia, prioridadTexto))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(abrirPendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(actividadId.toInt(), notificacion)
    }
}
