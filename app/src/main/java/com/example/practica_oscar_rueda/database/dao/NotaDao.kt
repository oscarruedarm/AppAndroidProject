package com.example.practica_oscar_rueda.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.practica_oscar_rueda.database.entities.Nota
import kotlinx.coroutines.flow.Flow

@Dao
interface NotaDao {

    // Funciones CRUD para las notas
    @Insert
    suspend fun insertNota(nota: Nota):Long
    @Update
    suspend fun updateNota(nota: Nota)
    @Delete
    suspend fun deleteNota(nota: Nota)

    // Consulta para obtener todas las notas
    @Query("SELECT * FROM notas WHERE UserEmail = :email ORDER BY id desc ")
    fun getNotasByUsuario(email: String): Flow<List<Nota>>

    //traer una nota por id
    @Query("SELECT * FROM notas WHERE id = :id")
    suspend fun getNotaById(id: Int): Nota?
}