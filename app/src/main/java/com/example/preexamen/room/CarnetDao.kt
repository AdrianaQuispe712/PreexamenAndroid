package com.example.preexamen.room

import androidx.room.*

// Data Access Object (DAO)
// Interfaz que define los métodos para acceder a la BD y para realizar operaciones CRUD
@Dao
interface CarnetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE) // Si hay conflictos, reemplaza
    suspend fun insert(carnet: CarnetEntity)

    @Update
    suspend fun update(carnet: CarnetEntity)

    @Delete
    suspend fun delete(carnet: CarnetEntity)

    @Query("SELECT * FROM carnets ORDER BY carnet DESC")
    suspend fun getAllCarnets(): List<CarnetEntity>

    @Query("SELECT * FROM carnets WHERE carnet = :carnetNum")
    suspend fun getCarnetByNumber(carnetNum: Int): CarnetEntity?

    @Query("DELETE FROM carnets")
    suspend fun deleteAll()
}