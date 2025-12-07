package com.example.preexamen

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.preexamen.room.CarnetDao
import com.example.preexamen.room.CarnetEntity

// Clase abstracta que define la base de datos de Room
@Database(entities = [CarnetEntity::class], version = 1, exportSchema = false) // Entidades y versión de la BD
abstract class Parcial2 : RoomDatabase() {

    abstract fun carnetDao(): CarnetDao // DAO para interactuar con la BD

    companion object {
        @Volatile
        private var INSTANCE: Parcial2? = null // Instancia única de la BD

        // Usamos el patron Singleton para obtener la base de datos
        fun getDatabase(context: Context): Parcial2 {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    Parcial2::class.java,
                    "Parcial2"
                ).build()
                INSTANCE = instance
                instance
            }
        }

    }
}