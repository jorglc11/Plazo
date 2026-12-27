package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos local Room de Plazo.
 * Funciona completamente sin conexión a internet y sin credenciales externas.
 */
@Database(entities = [ActividadEntity::class], version = 1, exportSchema = false)
abstract class PlazoDatabase : RoomDatabase() {

    abstract fun actividadDao(): ActividadDao

    companion object {
        private const val NOMBRE_BD = "plazo_actividades.db"

        @Volatile
        private var instancia: PlazoDatabase? = null

        /** Obtiene la instancia singleton segura para múltiples hilos de la base de datos. */
        fun obtenerInstancia(contexto: Context): PlazoDatabase {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    contexto.applicationContext,
                    PlazoDatabase::class.java,
                    NOMBRE_BD,
                ).build().also { instancia = it }
            }
        }
    }
}
