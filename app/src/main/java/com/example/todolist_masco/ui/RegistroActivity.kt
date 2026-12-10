
package com.example.todolist_masco.ui


import java.io.IOException
import java.net.SocketTimeoutException
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.todolist_masco.MainActivity
import com.example.todolist_masco.R
import com.example.todolist_masco.data.*
import com.example.todolist_masco.core.SessionManager
import com.example.todolist_masco.network.RetrofitClient
import com.example.todolist_masco.network.CrearUsuarioApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegistroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantalla_registro)

        val db = AppDatabase.getInstance(this)
        val dao = db.todoDao()

        val txtNombre = findViewById<EditText>(R.id.txtNombre)
        val txtCorreo = findViewById<EditText>(R.id.txtCorreo)
        val txtClave = findViewById<EditText>(R.id.txtClave)
        val txtConfirmar = findViewById<EditText>(R.id.txtConfirmar)
        val boton = findViewById<Button>(R.id.btnRegistrar)

        boton.setOnClickListener {

            val nombre = txtNombre.text.toString().trim()
            val correo = txtCorreo.text.toString().trim().lowercase()
            val clave = txtClave.text.toString()
            val confirmar = txtConfirmar.text.toString()

            when {
                nombre.isBlank() ->
                    txtNombre.error = "Escribe tu nombre"

                nombre.length < 3 ->
                    txtNombre.error = "Mínimo 3 caracteres"

                !Patterns.EMAIL_ADDRESS.matcher(correo).matches() ->
                    txtCorreo.error = "Escribe un correo válido"

                clave.isBlank() ->
                    txtClave.error = "Escribe una contraseña"

                clave.length < 8 ->
                    txtClave.error = "Mínimo 8 caracteres"

                clave != confirmar ->
                    txtConfirmar.error = "Las contraseñas no coinciden"

                else -> {
                    lifecycleScope.launch {

                        val textoOriginal = boton.text
                        boton.isEnabled = false
                        boton.text = "Registrando..."
                        var creadoEnServidor = false

                        try {

                            val existente = withContext(Dispatchers.IO) {
                                dao.usuarioPorCorreo(correo)
                            }

                            if (existente != null) {
                                txtCorreo.error = "Ese correo ya está registrado"
                                return@launch
                            }

                            val datos = CrearUsuarioApi(
                                nombre,
                                correo,
                                clave,
                                "https://example.com/foto.jpg"
                            )

                            val respuesta =
                                RetrofitClient.api.crearUsuario(datos)

                            if (respuesta.isSuccessful) {

                                creadoEnServidor = true

                                val id = withContext(Dispatchers.IO) {

                                    db.runInTransaction<Long> {

                                        val nuevoId = dao.insertarUsuario(
                                            Usuario(
                                                nombre = nombre,
                                                correo = correo,
                                                clave = clave
                                            )
                                        )

                                        for (categoria in listOf(
                                            "Personal",
                                            "Hogar",
                                            "Escuela"
                                        )) {
                                            dao.insertarCategoria(
                                                Categoria(
                                                    usuarioId = nuevoId,
                                                    nombre = categoria
                                                )
                                            )
                                        }

                                        nuevoId
                                    }
                                }

                                SessionManager(this@RegistroActivity)
                                    .saveSession(id, nombre)

                                Toast.makeText(
                                    this@RegistroActivity,
                                    "Cuenta creada correctamente",
                                    Toast.LENGTH_SHORT
                                ).show()

                                val intent = Intent(
                                    this@RegistroActivity,
                                    MainActivity::class.java
                                )

                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                                startActivity(intent)
                                finish()

                            } else {

                                val mensaje = when (respuesta.code()) {
                                    400 -> "Datos inválidos"
                                    409 -> "Ese correo ya existe en el servidor"
                                    else -> "Error HTTP ${respuesta.code()}"
                                }

                                Toast.makeText(
                                    this@RegistroActivity,
                                    mensaje,
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                        } catch (e: CancellationException) {
                            throw e

                        } catch (e: Exception) {

                            val mensaje = when {
                                creadoEnServidor ->
                                    "Cuenta creada en el servidor, pero ocurrió un error local"

                                e is SocketTimeoutException ->
                                    "El servidor tardó demasiado en responder"

                                e is IOException ->
                                    "Error de conexión. Revisa tu red"

                                else ->
                                    "No se pudo completar el registro"
                            }

                            Toast.makeText(
                                this@RegistroActivity,
                                mensaje,
                                Toast.LENGTH_LONG
                            ).show()

                        } finally {
                            boton.isEnabled = true
                            boton.text = textoOriginal
                        }
                    }
                }
            }
        }

        findViewById<TextView>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }
}
