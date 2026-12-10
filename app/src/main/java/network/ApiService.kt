package com.example.todolist_masco.network

import retrofit2.Response
import retrofit2.http.*


interface ApiService {
    @GET("health")
    suspend fun verificarServidor(): Response<EstadoServidor>

    @GET("users")
    suspend fun obtenerUsuarios(): Response<List<UsuarioApi>>

    @POST("users")
    suspend fun crearUsuario(@Body usuario: CrearUsuarioApi): Response<UsuarioApi>

    @PATCH("users/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: String,
        @Body datos: ActualizarUsuarioApi
    ): Response<UsuarioApi>

    @DELETE("users/{id}")
    suspend fun eliminarUsuario(@Path("id") id: String): Response<Unit>
}

data class EstadoServidor(val status: String)