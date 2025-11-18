package com.example.practica_oscar_rueda.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notas")
data class Nota(
    @PrimaryKey(autoGenerate = true)
    val id : Int = 0,
    var texto: String,
    val UserEmail: String,)