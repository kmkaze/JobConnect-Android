package com.jobconnect.app

import android.app.AlertDialog
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jobconnect.app.models.CrearOfertaRequest
import com.jobconnect.app.models.Oferta
import com.jobconnect.app.models.PostulacionRequest
import com.jobconnect.app.network.RetrofitClient
import kotlinx.coroutines.launch

class OfertasFragment : Fragment() {

    private lateinit var prefs: SharedPreferences
    private val ofertasAplicadas = mutableSetOf<Int>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_ofertas, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = requireContext().getSharedPreferences("jobconnect_prefs", android.content.Context.MODE_PRIVATE)

        val rol = prefs.getString("rol", "usuario")
        val btnPublicar = view.findViewById<Button>(R.id.btnPublicar)

        if (rol == "admin") btnPublicar.visibility = View.VISIBLE

        btnPublicar.setOnClickListener { mostrarDialogoPublicar() }

        cargarOfertas(view)
    }

    private fun cargarOfertas(view: View) {
        val tvCargando = view.findViewById<TextView>(R.id.tvCargando)
        val rvOfertas  = view.findViewById<RecyclerView>(R.id.rvOfertas)
        tvCargando.visibility = View.VISIBLE
        rvOfertas.visibility  = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getOfertas()
                if (response.isSuccessful) {
                    val ofertas: List<Oferta> = response.body() ?: emptyList()
                    rvOfertas.layoutManager = LinearLayoutManager(requireContext())
                    rvOfertas.adapter = OfertasAdapter(ofertas, ofertasAplicadas) { oferta ->
                        aplicar(oferta.id, rvOfertas)
                    }
                    tvCargando.visibility = View.GONE
                    rvOfertas.visibility  = View.VISIBLE
                    if (ofertas.isEmpty()) {
                        tvCargando.text       = "No hay ofertas disponibles"
                        tvCargando.visibility = View.VISIBLE
                    }
                }
            } catch (e: Exception) {
                tvCargando.text = "Error de conexión"
            }
        }
    }

    private fun aplicar(ofertaId: Int, rv: RecyclerView) {
        val usuarioId = prefs.getInt("usuarioId", -1)
        if (usuarioId == -1) return

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.aplicar(PostulacionRequest(usuarioId, ofertaId))
                if (response.isSuccessful) {
                    ofertasAplicadas.add(ofertaId)
                    rv.adapter?.notifyDataSetChanged()
                    Toast.makeText(requireContext(), "¡Postulación exitosa!", Toast.LENGTH_SHORT).show()
                } else if (response.code() == 409) {
                    Toast.makeText(requireContext(), "Ya aplicaste a esta oferta", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun mostrarDialogoPublicar() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_publicar_oferta, null)
        AlertDialog.Builder(requireContext())
            .setTitle("Publicar Oferta")
            .setView(dialogView)
            .setPositiveButton("Publicar") { _, _ ->
                val titulo      = dialogView.findViewById<EditText>(R.id.etTitulo).text.toString().trim()
                val empresa     = dialogView.findViewById<EditText>(R.id.etEmpresa).text.toString().trim()
                val ubicacion   = dialogView.findViewById<EditText>(R.id.etUbicacion).text.toString().trim()
                val salario     = dialogView.findViewById<EditText>(R.id.etSalario).text.toString().trim()
                val descripcion = dialogView.findViewById<EditText>(R.id.etDescripcion).text.toString().trim()

                if (titulo.isEmpty() || empresa.isEmpty() || ubicacion.isEmpty() || descripcion.isEmpty()) {
                    Toast.makeText(requireContext(), "Completa los campos obligatorios", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.apiService.publicarOferta(
                            CrearOfertaRequest(titulo, empresa, ubicacion, salario.ifEmpty { null }, descripcion)
                        )
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "¡Oferta publicada!", Toast.LENGTH_SHORT).show()
                            view?.let { cargarOfertas(it) }
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Error al publicar", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}