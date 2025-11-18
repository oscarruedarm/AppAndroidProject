package com.example.practica_oscar_rueda.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.practica_oscar_rueda.database.entities.Usuario

@Dao
interface UsuarioDao {
    // Busca un usuario por su email
    @Query(value = "SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun findUserByEmail(email: String): Usuario?

    // Busca un usuario por su email y contraseña
    @Query(value = "SELECT * FROM usuarios WHERE email = :email AND password = :password")
    suspend fun getUserByEmailAndPassword(email: String, password: String): Usuario?

    // Registra un usuario. Si ya existe, da null
    // al no permitir varios parametros, le pasamos directamente le objeto user que tiene ya sus atributos propios de email y password
    @Insert(onConflict = OnConflictStrategy.NONE)
    suspend fun registerUser(usuario: Usuario)


}