package com.jobconnect.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jobconnect.app.models.Oferta

class OfertasAdapter(
    private val ofertas: List<Oferta>,
    private val ofertasAplicadas: MutableSet<Int>,
    private val onAplicar: (Oferta) -> Unit
) : RecyclerView.Adapter<OfertasAdapter.OfertaViewHolder>() {

    inner class OfertaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo: TextView     = view.findViewById(R.id.tvTitulo)
        val tvEmpresa: TextView    = view.findViewById(R.id.tvEmpresa)
        val tvUbicacion: TextView  = view.findViewById(R.id.tvUbicacion)
        val tvSalario: TextView    = view.findViewById(R.id.tvSalario)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcion)
        val btnAplicar: Button     = view.findViewById(R.id.btnAplicar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfertaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_oferta, parent, false)
        return OfertaViewHolder(view)
    }

    override fun onBindViewHolder(holder: OfertaViewHolder, position: Int) {
        val oferta = ofertas[position]

        holder.tvTitulo.text      = oferta.titulo
        holder.tvEmpresa.text     = oferta.empresa
        holder.tvUbicacion.text   = "📍 ${oferta.ubicacion}"
        holder.tvSalario.text     = "💰 ${oferta.salario ?: "A convenir"}"
        holder.tvDescripcion.text = oferta.descripcion

        // Si ya aplicó, deshabilitar el botón
        if (ofertasAplicadas.contains(oferta.id)) {
            holder.btnAplicar.text      = "✓ Ya aplicaste"
            holder.btnAplicar.isEnabled = false
            holder.btnAplicar.backgroundTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#9E9E9E"))
        } else {
            holder.btnAplicar.text      = "Aplicar"
            holder.btnAplicar.isEnabled = true
            holder.btnAplicar.backgroundTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#1565C0"))
            holder.btnAplicar.setOnClickListener { onAplicar(oferta) }
        }
    }

    override fun getItemCount() = ofertas.size
}