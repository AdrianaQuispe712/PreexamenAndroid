package com.example.preexamen.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "carnets")
data class CarnetEntity(
    @PrimaryKey()
    val carnet: Int = 0,
    val nuevoCarnet: Int,
    val qr: String
)