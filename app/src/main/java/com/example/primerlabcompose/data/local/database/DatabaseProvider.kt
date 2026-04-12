package com.example.primerlabcompose.data.local.database

import android.content.Context
import androidx.room.Room

/**
 * Punto de acceso singleton para crear y reutilizar la instancia de Room.
 */
object DatabaseProvider {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "primer_lab_compose.db"
            )
                .fallbackToDestructiveMigration(false)
                .build()
                .also { INSTANCE = it }
        }
    }
}

