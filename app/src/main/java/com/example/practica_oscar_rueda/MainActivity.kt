package com.example.practica_oscar_rueda

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.lifecycleScope
import com.example.practica_oscar_rueda.database.MyAplication
import com.example.practica_oscar_rueda.database.NotasDatabase
import com.example.practica_oscar_rueda.database.dao.NotaDao
import com.example.practica_oscar_rueda.database.dao.UsuarioDao
import com.example.practica_oscar_rueda.database.entities.Usuario
import com.example.practica_oscar_rueda.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : AppCompatActivity() {

    private lateinit var _binding: ActivityMainBinding
    private lateinit var usuarioDao: UsuarioDao
    private lateinit var notaDao: NotaDao
    private lateinit var notasDatabase: NotasDatabase
    private val binding: ActivityMainBinding get() = _binding

    ///prefenrecias
    private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")

    private val USER_EMAIL_KEY = stringPreferencesKey("user_email")

    private val REMBER_EMAIL_KEY = booleanPreferencesKey("remember_email")

    override fun onCreate(savedInstanceState: Bundle?) {

        runBlocking {
            val prefs = applicationContext.dataStore.data.first()
            val isDarkMode = prefs[DARK_MODE_KEY] ?: false
            AppCompatDelegate.setDefaultNightMode(
                if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        super.onCreate(savedInstanceState)

        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //acceso a las queries a la base de datos
        notasDatabase = (applicationContext as MyAplication).room
        usuarioDao = notasDatabase.usuarioDao()
        notaDao = notasDatabase.notaDao()

        readPreferences()
        registerUser()
        loginUser()
    }


    private fun readPreferences() {
        lifecycleScope.launch {
            val prefs = applicationContext.dataStore.data.first()
            val recuerda = prefs[REMBER_EMAIL_KEY] ?: false
            val recuerdaEmail = prefs[USER_EMAIL_KEY]

            if (recuerda && recuerdaEmail != null) {
                val usuario = usuarioDao.findUserByEmail(recuerdaEmail)
                usuario?.let {
                    binding.etEmail.setText(it.email)
                    binding.etPassword.setText(it.password)
                }
            }
        }
    }

    private fun registerUser(){
        binding.btnRegister.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            //validamos campos vacios
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener //detiene la ejecucion
            } else {
                lifecycleScope.launch {
                    val usuarioExistente = usuarioDao.findUserByEmail(email)
                    //val nuevoUsuario = usuarioDao.registerUser(email, password)
                    if (usuarioExistente != null) {
                        Toast.makeText(this@MainActivity, "El usuario ya está registrado", Toast.LENGTH_SHORT)
                            .show()
                    } else {
                        //registrar usuario
                        usuarioDao.registerUser(Usuario(email, password))
                        Toast.makeText(this@MainActivity, "Usuario registrado exitosamente", Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }
        }
    }

    private fun loginUser() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            lifecycleScope.launch {
                val usuario = usuarioDao.getUserByEmailAndPassword(email, password)
                //validamos si el usuario existe
                val usuarioNoRegistrado = usuarioDao.findUserByEmail(email)
                if (usuarioNoRegistrado == null) {
                    Toast.makeText(this@MainActivity, "El usuario no está registrado", Toast.LENGTH_SHORT)
                        .show()
                    return@launch
                }
                //validamos si las credenciales son correctas
                if (usuario != null && usuario.password == password) {
                    Toast.makeText(this@MainActivity, "Inicio de sesión exitoso", Toast.LENGTH_SHORT)
                        .show()
                    val intent = Intent(this@MainActivity, NotesActivity::class.java)
                    intent.putExtra("email", email)
                    startActivity(intent)
                    //limpiamos campos
                    binding.etEmail.text?.clear()
                    binding.etPassword.text?.clear()
                } else {
                    Toast.makeText(this@MainActivity, "Credenciales incorrectas", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
    }
}

