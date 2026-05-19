package com.jobconnect.app.network

import com.jobconnect.app.models.AuthResponse
import com.jobconnect.app.models.CrearOfertaRequest
import com.jobconnect.app.models.LoginRequest
import com.jobconnect.app.models.MensajeResponse
import com.jobconnect.app.models.Oferta
import com.jobconnect.app.models.PostulacionRequest
import com.jobconnect.app.models.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import com.jobconnect.app.models.EstadisticasResponse

interface ApiService {

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("api/ofertas")
    suspend fun getOfertas(): Response<List<Oferta>>

    @POST("api/ofertas/aplicar")
    suspend fun aplicar(@Body request: PostulacionRequest): Response<MensajeResponse>

    @POST("api/ofertas/publicar")
    suspend fun publicarOferta(@Body request: CrearOfertaRequest): Response<MensajeResponse>

    @GET("api/ofertas/mispostulaciones/{usuarioId}")
    suspend fun getMisPostulaciones(@Path("usuarioId") usuarioId: Int): Response<List<Int>>

    @GET("api/ofertas/estadisticas")
    suspend fun getEstadisticas(): Response<EstadisticasResponse>
}