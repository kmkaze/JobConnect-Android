package com.jobconnect.app.models

data class RegisterRequest(
    val cedula: String,
    val nombre: String,
    val apellido: String,
    val celular: String,
    val correo: String,
    val contrasena: String
)

data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class AuthResponse(
    val mensaje: String,
    val id: Int? = null,
    val nombre: String? = null,
    val apellido: String? = null,
    val correo: String? = null,
    val cedula: String? = null,
    val rol: String? = null
)
data class Oferta(
    val id: Int,
    val titulo: String,
    val empresa: String,
    val ubicacion: String,
    val salario: String?,
    val descripcion: String
)

data class PostulacionRequest(
    val usuarioId: Int,
    val ofertaId: Int
)

data class MensajeResponse(
    val mensaje: String
)

data class CrearOfertaRequest(
    val titulo: String,
    val empresa: String,
    val ubicacion: String,
    val salario: String?,
    val descripcion: String
)

data class EstadisticaOferta(
    val ofertaId: Int,
    val titulo: String,
    val empresa: String,
    val postulados: Int
)

data class EstadisticasResponse(
    val totalPostulaciones: Int,
    val totalUsuarios: Int,
    val ofertas: List<EstadisticaOferta>
)