package com.example.practica_oscar_rueda

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.practica_oscar_rueda.database.MyAplication
import com.example.practica_oscar_rueda.database.NotasDatabase
import com.example.practica_oscar_rueda.database.dao.NotaDao
import com.example.practica_oscar_rueda.database.dao.UsuarioDao
import com.example.practica_oscar_rueda.database.entities.Nota
import com.example.practica_oscar_rueda.databinding.ActivityAddNoteBinding
import com.example.practica_oscar_rueda.databinding.ActivityDeleteNoteBinding
import com.example.practica_oscar_rueda.databinding.ActivityNotesBinding
import kotlinx.coroutines.launch


class NotesActivity : AppCompatActivity() {
    private lateinit var adapter: Adapter
    private lateinit var usuarioDao: UsuarioDao
    private lateinit var notaDao: NotaDao
    private lateinit var notasDatabase: NotasDatabase
    private lateinit var _binding: ActivityNotesBinding

    //recuprero email de login
    private lateinit var email: String

    private val binding: ActivityNotesBinding get() = _binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _binding = ActivityNotesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        notasDatabase = (applicationContext as MyAplication).room
        usuarioDao = notasDatabase.usuarioDao()
        notaDao = notasDatabase.notaDao()


        email = intent.getStringExtra("email").toString()
        initRecyclerView()
        observeNotes()
        createNote()
        goToDataStore()
    }

    //metodo para crear nota
    fun createNote() {
        binding.btnAdd.setOnClickListener {
            //obtenemos solo texto y lo guardamos en una variable
            val title = binding.editTextNota.text.toString().trim()
            //si el texto no es vacio creamos la nota
            if (title.isNotEmpty()){
                val nota = Nota(texto = title, UserEmail = email)
                lifecycleScope.launch {
                    val id = notaDao.insertNota(nota)
                }
            } else {
                //si esta vacio el texto mostramos un mensaje
                Toast.makeText(this, "No se puede crear una nota vacia", Toast.LENGTH_SHORT).show()
            }
        }
    }

    //iniciar recyclerview
    fun initRecyclerView() {
        //nuevo
        val manager = LinearLayoutManager(this)
        manager.orientation = LinearLayoutManager.VERTICAL
        binding.recyclerNotas.layoutManager = manager
        binding.recyclerNotas.setHasFixedSize(true)
        //nuevo
        adapter = Adapter(
            emptyList(),
            editar = { note -> onItemSelected(note) },
            borrar = { note -> onDeleteNota(note) }
        )
        binding.recyclerNotas.adapter = adapter
    }

    //metodo para borrar notas
    fun onDeleteNota(nota: Nota) {
        val binding = ActivityDeleteNoteBinding.inflate(layoutInflater)
        val pestana = AlertDialog.Builder(this)
            .setView(binding.root)
            .create()
        binding.btnDelete.setOnClickListener {
            lifecycleScope.launch {
                notaDao.deleteNota(nota)
                pestana.dismiss()
            }
        }
        binding.btnCancel.setOnClickListener {
            pestana.dismiss()
        }
        pestana.show()
    }

    // metodo para observar las notas
    private fun observeNotes() {
        lifecycleScope.launch {
            notaDao.getNotasByUsuario(email).collect {
                adapter.updateList(it)
            }
        }
    }

    //metodo para editar notas
    fun onItemSelected(nota: Nota) {
        val binding = ActivityAddNoteBinding.inflate(layoutInflater)
        val pestaña = AlertDialog.Builder(this)
            .setView(binding.root)
            .create()
        binding.tvEditNote.setText("Editar nota")
        binding.btnSave.setOnClickListener {
            val nuevoTexto = binding.etText.text.toString()

            nota.texto = nuevoTexto
            lifecycleScope.launch {
                notaDao.updateNota(nota)
                pestaña.dismiss()
            }
        }
        binding.btnCancel.setOnClickListener {
            pestaña.dismiss()
        }
        pestaña.show()
    }
    //metodo para ir a data store
    fun goToDataStore(){
        binding.imageButton.setOnClickListener {
            val intent = Intent(this, DataStoreActivity::class.java)
            intent.putExtra("email", email)
            startActivity(intent)
        }
    }
}

