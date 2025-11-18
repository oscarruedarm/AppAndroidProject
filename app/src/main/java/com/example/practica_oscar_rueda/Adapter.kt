package com.example.practica_oscar_rueda

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.practica_oscar_rueda.database.entities.Nota

public class Adapter (private var list: List<Nota>, private val editar: (Nota) -> Unit, private val borrar: (Nota) -> Unit): RecyclerView.Adapter <ViewHolder>(){
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        return ViewHolder(layoutInflater.inflate(R.layout.nota_item, parent, false))
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = list[position]
        holder.render(item,editar,borrar)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun updateList(list: List<Nota>){
        this.list = list
        //notifica que se actualizo la lista
        notifyDataSetChanged()
    }
}