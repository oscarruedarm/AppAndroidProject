package com.example.practica_oscar_rueda

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.practica_oscar_rueda.database.entities.Nota
import com.example.practica_oscar_rueda.databinding.NotaItemBinding

class ViewHolder (view: View) : RecyclerView.ViewHolder(view){

    var binding = NotaItemBinding.bind(view)

    fun render(nota: Nota, editar:(Nota) -> Unit, borar:(Nota) -> Unit){
        binding.tvNote.text = nota.texto

        //binding de editar nota
        binding.btnEdit.setOnClickListener{
            editar(nota)
        }
        //binding de elimina
        binding.btnDelete.setOnClickListener{
            borar(nota)
        }
    }
}