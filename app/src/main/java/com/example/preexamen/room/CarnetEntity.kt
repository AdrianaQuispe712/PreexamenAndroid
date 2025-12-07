package com.example.preexamen.room

import androidx.room.Entity
import androidx.room.PrimaryKey

// Entidad que usara Room para generar la tabla en la BD
@Entity(tableName = "carnets") // Nombre de la tabla en la BD
data class CarnetEntity(
    @PrimaryKey() // Clave primaria
    val carnet: Int = 0,
    val nuevoCarnet: Int,
    val qr: String
)