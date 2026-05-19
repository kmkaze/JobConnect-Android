package com.jobconnect.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jobconnect.app.models.EstadisticaOferta

class EstadisticasAdapter(private val items: List<EstadisticaOferta>) :
    RecyclerView.Adapter<EstadisticasAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo:     TextView = view.findViewById(R.id.tvEstTitulo)
        val tvEmpresa:    TextView = view.findViewById(R.id.tvEstEmpresa)
        val tvPostulados: TextView = view.findViewById(R.id.tvEstPostulados)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(LayoutInflater.from(parent.context)
            .inflate(R.layout.item_estadistica, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvTitulo.text     = item.titulo
        holder.tvEmpresa.text    = item.empresa
        holder.tvPostulados.text = "${item.postulados} postulado${if (item.postulados != 1) "s" else ""}"
    }

    override fun getItemCount() = items.size
}