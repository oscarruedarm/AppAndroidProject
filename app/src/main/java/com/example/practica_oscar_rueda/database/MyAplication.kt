package com.example.practica_oscar_rueda.database

import android.app.Application
import androidx.room.Room

class MyAplication: Application() {
    // Instanciar Room
    lateinit var room: NotasDatabase

    override fun onCreate() {
        super.onCreate()
        // Inicializar en el onCreate
        room = Room.databaseBuilder(
            applicationContext,
            NotasDatabase::class.java,
            "NotasDatabase"
        )
            .build()
    }
}