package com.jobconnect.app

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jobconnect.app.network.RetrofitClient
import kotlinx.coroutines.launch
import com.jobconnect.app.models.EstadisticasResponse-

class PerfilFragment : Fragment() {

    private lateinit var prefs: SharedPreferences

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_perfil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = requireContext().getSharedPreferences("jobconnect_prefs", android.content.Context.MODE_PRIVATE)

        val nombre   = prefs.getString("nombre", "") ?: ""
        val apellido = prefs.getString("apellido", "") ?: ""
        val correo   = prefs.getString("correo", "") ?: ""
        val cedula   = prefs.getString("cedula", "") ?: ""
        val rol      = prefs.getString("rol", "usuario") ?: "usuario"

        // Header
        view.findViewById<TextView>(R.id.tvIniciales).text =
            "${nombre.firstOrNull() ?: ""}${apellido.firstOrNull() ?: ""}".uppercase()
        view.findViewById<TextView>(R.id.tvRolBadge).text =
            if (rol == "admin") "ADMINISTRADOR" else "USUARIO"
        view.findViewById<TextView>(R.id.tvNombreCompleto).text = "👤 $nombre $apellido"
        view.findViewById<TextView>(R.id.tvCorreoPerfil).text   = "✉️ $correo"
        view.findViewById<TextView>(R.id.tvCedulaPerfil).text   = "🪪 $cedula"

        val sectionUsuario = view.findViewById<LinearLayout>(R.id.sectionUsuario)
        val sectionAdmin   = view.findViewById<LinearLayout>(R.id.sectionAdmin)

        if (rol == "admin") {
            sectionAdmin.visibility   = View.VISIBLE
            sectionUsuario.visibility = View.GONE
            cargarEstadisticas(view)
        } else {
            sectionUsuario.visibility = View.VISIBLE
            sectionAdmin.visibility   = View.GONE
            cargarPostulaciones(view)
        }
    }

    private fun cargarEstadisticas(view: View) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getEstadisticas()
                if (response.isSuccessful) {
                    val data = response.body()

                    if (data != null) {
                        view.findViewById<TextView>(R.id.tvTotalPostulaciones).text =
                            data.totalPostulaciones.toString()
                        view.findViewById<TextView>(R.id.tvTotalUsuarios).text =
                            data.totalUsuarios.toString()

                        val rv = view.findViewById<RecyclerView>(R.id.rvEstadisticas)
                        rv.layoutManager = LinearLayoutManager(requireContext())
                        rv.adapter = EstadisticasAdapter(data.ofertas)
                    }
                }
            } catch (e: Exception) {
                // silencioso
            }
        }
    }

    private fun cargarPostulaciones(view: View) {
        val usuarioId = prefs.getInt("usuarioId", -1)
        if (usuarioId == -1) return

        val rv    = view.findViewById<RecyclerView>(R.id.rvPostulaciones)
        val tvSin = view.findViewById<TextView>(R.id.tvSinPostulaciones)

        lifecycleScope.launch {
            try {
                val respOfertas = RetrofitClient.apiService.getOfertas()
                val respIds     = RetrofitClient.apiService.getMisPostulaciones(usuarioId)

                if (respOfertas.isSuccessful && respIds.isSuccessful) {
                    val todasOfertas = respOfertas.body() ?: emptyList()
                    val misIds       = respIds.body() ?: emptyList()
                    val misOfertas   = todasOfertas.filter { it.id in misIds }

                    if (misOfertas.isEmpty()) {
                        tvSin.visibility = View.VISIBLE
                    } else {
                        rv.layoutManager = LinearLayoutManager(requireContext())
                        rv.adapter       = PostulacionesAdapter(misOfertas)
                        tvSin.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                tvSin.text       = "Error al cargar postulaciones"
                tvSin.visibility = View.VISIBLE
            }
        }
    }
}