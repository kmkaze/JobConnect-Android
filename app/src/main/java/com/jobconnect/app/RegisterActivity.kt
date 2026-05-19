package com.jobconnect.app



import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.jobconnect.app.models.RegisterRequest
import com.jobconnect.app.network.RetrofitClient
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var etCedula: EditText
    private lateinit var etNombre: EditText
    private lateinit var etApellido: EditText
    private lateinit var etCelular: EditText
    private lateinit var etCorreo: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnRegistrar: Button
    private lateinit var tvIrLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        etCedula     = findViewById(R.id.etCedula)
        etNombre     = findViewById(R.id.etNombre)
        etApellido   = findViewById(R.id.etApellido)
        etCelular    = findViewById(R.id.etCelular)
        etCorreo     = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        tvIrLogin    = findViewById(R.id.tvIrLogin)

        btnRegistrar.setOnClickListener {
            val cedula     = etCedula.text.toString().trim()
            val nombre     = etNombre.text.toString().trim()
            val apellido   = etApellido.text.toString().trim()
            val celular    = etCelular.text.toString().trim()
            val correo     = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            // Validaciones en Android
            if (cedula.isEmpty() || nombre.isEmpty() || apellido.isEmpty() ||
                celular.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Toast.makeText(this, "Correo no válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (contrasena.length < 6) {
                Toast.makeText(this, "La contraseña debe tener mínimo 6 caracteres", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnRegistrar.isEnabled = false
            btnRegistrar.text = "Registrando..."

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.apiService.register(
                        RegisterRequest(cedula, nombre, apellido, celular, correo, contrasena)
                    )

                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@RegisterActivity,
                            "¡Cuenta creada exitosamente!",
                            Toast.LENGTH_SHORT
                        ).show()
                        // Ir al login
                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                        finish()
                    } else {
                        val codigo = response.code()
                        val mensaje = when (codigo) {
                            409 -> "Ya existe una cuenta con ese correo o cédula"
                            400 -> "Datos inválidos, revisa los campos"
                            else -> "Error al registrar, intenta de nuevo"
                        }
                        Toast.makeText(this@RegisterActivity, mensaje, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Error de conexión: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    btnRegistrar.isEnabled = true
                    btnRegistrar.text = "Registrarse"
                }
            }
        }

        tvIrLogin.setOnClickListener {
            finish()
        }
    }
}