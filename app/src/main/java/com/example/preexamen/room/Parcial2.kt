package com.example.preexamen

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.preexamen.room.CarnetDao
import com.example.preexamen.room.CarnetEntity

@Database(entities = [CarnetEntity::class], version = 1, exportSchema = false)
abstract class Parcial2 : RoomDatabase() {

    abstract fun carnetDao(): CarnetDao

    companion object {
        @Volatile
        private var INSTANCE: Parcial2? = null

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