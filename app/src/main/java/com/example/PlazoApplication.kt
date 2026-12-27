package com.example

import android.app.Application
import com.example.data.ActividadRepository
import com.example.data.PlazoDatabase
import com.example.notifications.ProgramadorRecordatorios
import com.example.notifications.RecordatorioScheduler

/**
 * Clase Application que actúa como contenedor manual de dependencias (Room, Repository
 * y programador de recordatorios) y crea el canal de notificaciones al iniciar.
 */
class PlazoApplication : Application() {

    val database: PlazoDatabase by lazy {
        PlazoDatabase.obtenerInstancia(this)
    }

    val repository: ActividadRepository by lazy {
        ActividadRepository(database.actividadDao())
    }

    val recordatorios: ProgramadorRecordatorios by lazy {
        RecordatorioScheduler(this)
    }

    override fun onCreate() {
        super.onCreate()
        RecordatorioScheduler.crearCanalSiEsNecesario(this)
    }
}
