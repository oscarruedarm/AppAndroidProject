package com.example.practica_oscar_rueda.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.practica_oscar_rueda.database.dao.NotaDao
import com.example.practica_oscar_rueda.database.dao.UsuarioDao
import com.example.practica_oscar_rueda.database.entities.Nota
import com.example.practica_oscar_rueda.database.entities.Usuario

@Database(
    entities = [Usuario::class, Nota::class],
    version = 1,
    exportSchema = false
)
abstract class NotasDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun notaDao(): NotaDao

}