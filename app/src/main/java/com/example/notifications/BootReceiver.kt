package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.ActividadRepository
import com.example.data.PlazoDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Reprograma los recordatorios de todas las actividades pendientes cuando el dispositivo
 * termina de reiniciarse, ya que Android limpia las alarmas en cada apagado.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = PlazoDatabase.obtenerInstancia(context).actividadDao()
                val repository = ActividadRepository(dao)
                val scheduler = RecordatorioScheduler(context)
                repository.obtenerPendientes().forEach { actividad ->
                    scheduler.programar(actividad)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
