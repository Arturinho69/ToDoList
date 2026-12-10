package com.example.todolist_masco.network

data class CrearUsuarioApi(
    val name: String,
    val email: String,
    val password: String,
    val photoUrl: String? = null
)