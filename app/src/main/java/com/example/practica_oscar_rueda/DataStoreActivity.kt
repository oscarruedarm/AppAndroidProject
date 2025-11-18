package com.example.practica_oscar_rueda

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import com.example.practica_oscar_rueda.database.MyAplication
import com.example.practica_oscar_rueda.database.NotasDatabase
import com.example.practica_oscar_rueda.database.dao.NotaDao
import com.example.practica_oscar_rueda.database.dao.UsuarioDao
import com.example.practica_oscar_rueda.databinding.ActivityDataStoreBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

val Context.dataStore by preferencesDataStore(name = "settings")
class DataStoreActivity : AppCompatActivity() {

    private lateinit var _binding: ActivityDataStoreBinding
    private val binding : ActivityDataStoreBinding get() = _binding
    lateinit var notaDao: NotaDao
    private lateinit var usuarioDao: UsuarioDao
    private lateinit var notasDatabase: NotasDatabase
    private lateinit var user_email: String
    private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
    private val USER_EMAIL_KEY = stringPreferencesKey("user_email")

    private val REMBER_EMAIL_KEY = booleanPreferencesKey("remember_email")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _binding = ActivityDataStoreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //inicializamos la base de datos
        notasDatabase = (applicationContext as MyAplication).room
        usuarioDao = notasDatabase.usuarioDao()
        notaDao = notasDatabase.notaDao()
        //recuperamos email
        user_email = intent.getStringExtra("email") ?: ""

        cargarPreferenciasUsuario()

        //listener del click modo oscuro
            binding.sDarkMode.setOnCheckedChangeListener { _, isChecked ->
                lifecycleScope.launch {
                    saveDarkModeState(isChecked)
                    // Actualizar el modo de noche en función del estado del switch
                    AppCompatDelegate.setDefaultNightMode(
                        if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                    )
                }
            }

        //listener del click recordar usuario
            binding.sRecordUser.setOnCheckedChangeListener { _, isChecked ->
                lifecycleScope.launch {
                    saveRememberUserState(isChecked)
                    if (isChecked) {
                        guardaDatosUsuario(user_email)
                    } else {
                        borrarRecordarUsuario()
                    }
                }
            }
        }

        // Función para guardar el estado del modo oscuro
        private suspend fun saveDarkModeState(isDarkMode: Boolean) {
            dataStore.edit { preferences ->
                preferences[DARK_MODE_KEY] = isDarkMode
            }
        }

        // Función para guardar los datos del usuario
        private suspend fun guardaDatosUsuario(email: String) {
            dataStore.edit { preferences ->
                preferences[USER_EMAIL_KEY] = email
            }
        }

        // metodo para cargar las preferencias guardadas y actualizar la UI
        fun cargarPreferenciasUsuario() {
            lifecycleScope.launch {
                val preferences = dataStore.data.first() // Lee los datos una sola vez
                // Actualiza el switch del modo oscuro
                val isDarkMode = preferences[DARK_MODE_KEY] ?: false
                val remeberUser = preferences[REMBER_EMAIL_KEY] ?: false

                binding.sDarkMode.isChecked = isDarkMode
                binding.sRecordUser.isChecked = remeberUser
            }
        }
    //metodo para borrar los datos del usuario
        private suspend fun borrarRecordarUsuario() {
            dataStore.edit { preferences ->
                preferences.remove(USER_EMAIL_KEY)
            }
        }
    //metodo para guardar el estado de recordar usuario
    private suspend fun saveRememberUserState(isRemember: Boolean) {
        dataStore.edit { preferences ->
            preferences[REMBER_EMAIL_KEY] = isRemember
        }
    }
}




