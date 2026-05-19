package com.jobconnect.app


import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.jobconnect.app.models.LoginRequest
import com.jobconnect.app.network.RetrofitClient
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etCorreo: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvIrRegistro: TextView
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        prefs = getSharedPreferences("jobconnect_prefs", MODE_PRIVATE)

        // Si ya hay sesión activa, ir directo al Home
        if (prefs.getString("nombre", null) != null) {
            irAHome()
            return
        }

        etCorreo     = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnLogin     = findViewById(R.id.btnLogin)
        tvIrRegistro = findViewById(R.id.tvIrRegistro)

        btnLogin.setOnClickListener {
            val correo     = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            // Validaciones en Android
            if (correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Toast.makeText(this, "Correo no válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            btnLogin.text = "Ingresando..."

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.apiService.login(
                        LoginRequest(correo, contrasena)
                    )

                    if (response.isSuccessful) {
                        val body = response.body()!!
                        // Guardar sesión
                        prefs.edit()
                            .putString("nombre", body.nombre)
                            .putString("apellido", body.apellido)
                            .putString("correo", body.correo)
                            .putString("cedula", body.cedula)
                            .putInt("usuarioId", body.id ?: -1)
                            .putString("rol", body.rol)
                            .apply()
                        irAHome()
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "Correo o contraseña incorrectos",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Error de conexión: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    btnLogin.isEnabled = true
                    btnLogin.text = "Iniciar sesión"
                }
            }
        }

        tvIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun irAHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}