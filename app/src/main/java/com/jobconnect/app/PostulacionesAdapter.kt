package com.jobconnect.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jobconnect.app.models.Oferta

class PostulacionesAdapter(private val ofertas: List<Oferta>) :
    RecyclerView.Adapter<PostulacionesAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo:   TextView = view.findViewById(R.id.tvTitulo)
        val tvEmpresa:  TextView = view.findViewById(R.id.tvEmpresa)
        val tvUbicacion:TextView = view.findViewById(R.id.tvUbicacion)
        val tvSalario:  TextView = view.findViewById(R.id.tvSalario)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_postulacion, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val o = ofertas[position]
        holder.tvTitulo.text    = o.titulo
        holder.tvEmpresa.text   = o.empresa
        holder.tvUbicacion.text = "📍 ${o.ubicacion}"
        holder.tvSalario.text   = "💰 ${o.salario ?: "A convenir"}"
        holder.tvDescripcion.text = o.descripcion
    }

    override fun getItemCount() = ofertas.size
}