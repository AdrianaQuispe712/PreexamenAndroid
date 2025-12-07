package com.example.preexamen.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "carnets")
data class CarnetEntity(
    @PrimaryKey(autoGenerate = true)
    val pk: Int = 0,
    val carnet: Int,
    val nuevoCarnet: Int,
    val qr: String
)